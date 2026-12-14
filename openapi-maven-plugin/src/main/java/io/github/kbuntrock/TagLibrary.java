package io.github.kbuntrock;

import io.github.kbuntrock.configuration.ApiConfiguration;
import io.github.kbuntrock.configuration.library.reader.BeanDefinitionUtils;
import io.github.kbuntrock.context.ApiContext;
import io.github.kbuntrock.javadoc.ClassDocumentation;
import io.github.kbuntrock.model.*;
import io.github.kbuntrock.model.annotation.OperationRequestBody;
import io.github.kbuntrock.model.annotation.OperationResponse;
import io.github.kbuntrock.reflection.PolymorphicHierarchy;
import io.github.kbuntrock.utils.OpenApiTypeResolver;
import io.github.kbuntrock.yaml.model.ChildObject;
import io.github.kbuntrock.yaml.model.SecurityScheme;
import org.apache.commons.lang3.StringUtils;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Central registry for discovered API {@link Tag}s and the associated model {@link DataObject}s
 * that must be included under OpenAPI components/schemas.
 * <p>
 * Responsibilities:
 * - Maintain the list of tags as they are discovered and eagerly explore their endpoints.
 * - Traverse response and parameter models to collect schema {@link DataObject}s, avoiding duplicates.
 * - Handle generic types, arrays, and interface getter-derived properties.
 * - Provide deterministic, human-friendly schema reference names and resolve name collisions.
 * <p>
 * Notes on traversal:
 * - Deduplication is based on a stable {@link DataObject#getSignature()} to prevent infinite recursion.
 * - Only "reference objects" (objects that should be emitted as named schemas) are added directly to the set.
 * - Generic containers are traversed to their context-aware type arguments before inspection.
 */
public class TagLibrary {

	public static final String METHOD_GET_PREFIX = "get";
	public static final int METHOD_GET_PREFIX_SIZE = METHOD_GET_PREFIX.length();
	public static final String METHOD_IS_PREFIX = "is";
	public static final int METHOD_IS_PREFIX_SIZE = METHOD_IS_PREFIX.length();

	/** Type resolver used when building {@link DataObject}s for schema exploration. */
	private final OpenApiTypeResolver openApiTypeResolver;
	/** Plugin execution context (logger, configuration access, class loader). */
	private final ApiContext context;
	/** Current API configuration. */
	private final ApiConfiguration apiConfiguration;
	/** Optional map of class canonical names to extracted javadoc metadata. */
	private Map<String, ClassDocumentation> javadocMap;

	/** All collected tags (controllers). */
	private final List<Tag> tags = new ArrayList<>();
	/** Set of schema objects destined for components/schemas. */
	private final Map<DataObject, DataObject> schemaObjects = new HashMap<>();
	/** Guard set of visited signatures to avoid re-processing and cycles. */
	private final Map<String, Flow> exploredSignatures = new HashMap<>();
	/** Convenience index to look up schema object by its Java class. */
	final Map<Class, DataObject> classToSchemaObject = new HashMap<>();
	/** Map of security schemes by name */
	private final Map<String, SecurityScheme> securitySchemes = new LinkedHashMap<>();

	public TagLibrary(final ApiContext context, Map<String, ClassDocumentation> javadocMap) {
		this.openApiTypeResolver = context.getOpenApiTypeResolver();
		this.apiConfiguration = context.getApiConfiguration();
		this.javadocMap = javadocMap;
		this.context = context;
	}

	/**
	 * Register a discovered tag and immediately explore its endpoints to collect schema models.
	 *
	 * @param tag
	 *            the controller tag to register
	 */
	public void addTag(final Tag tag) {
		tags.add(tag);
		if(tag.getSecuritySchemes() != null) {
			for(final SecurityScheme scheme : tag.getSecuritySchemes()) {
				addSecurityScheme(scheme);
			}
		}
		exploreTagObjects(tag);
	}

	public void addSecurityScheme(SecurityScheme scheme) {
		if(StringUtils.isEmpty(scheme.getRawName())) {
			context.getLogger().warn("A SecurityScheme without a name has been discarded.");
			return;
		}
		if(securitySchemes.containsKey(scheme.getRawName())) {
			context.getLogger().warn(
				"Multiple SecurityScheme with the same name (" + scheme.getRawName() + ") are defined. Keeping the first one.");
			return;
		}
		securitySchemes.put(scheme.getRawName(), scheme);
	}

	/**
	 * Add an extra data object explicitly configured by the user so that it appears in the schema section,
	 * even if not directly referenced by any endpoint.
	 *
	 * @param clazz
	 */
	public void addExtraClass(final Class clazz) {
		final DataObject dataObject = new DataObject(clazz, context, Flow.INPUT_OUTPUT);
		exploreDataObject(dataObject);
	}

	/**
	 * Analyse all endpoints of a tag (aka a REST controller) to extract all objects which will be written
	 * in the schema section: parameters and responses.
	 *
	 * @param tag
	 *            a rest controller
	 */
	private void exploreTagObjects(final Tag tag) {
		for(final Endpoint endpoint : tag.getEndpoints()) {
			if(endpoint.getResponseObject() != null) {
				exploreDataObject(endpoint.getResponseObject());
			}

			for(final ParameterObject parameterObject : endpoint.getParameters()) {
				exploreDataObject(parameterObject);
			}

			for(final OperationResponse operationResponse : endpoint.getOperationAnnotationInfo().getResponses()) {
				if(operationResponse.getDataObject() != null) {
					// If the response has a data object, it represents a response body to document.
					exploreDataObject(operationResponse.getDataObject());
				}
			}

			final OperationRequestBody operationRequestBody = endpoint.getOperationAnnotationInfo().getRequestBody();
			if(operationRequestBody != null && operationRequestBody.getDataObject() != null) {
				exploreDataObject(operationRequestBody.getDataObject());
			}
		}
	}

	/**
	 * Depth-first exploration of a {@link DataObject}, with cycle prevention and handling of references,
	 * generic containers, and Java arrays.
	 */
	private void exploreDataObject(final DataObject dataObject) {
		// Avoid revisiting the same logical object (prevents cycles and redundant work).
		Flow alreadyExploredFlow = exploredSignatures.putIfAbsent(dataObject.getSignature(), dataObject.getFlow());
		if(alreadyExploredFlow != null) {
			if(alreadyExploredFlow == Flow.INPUT_OUTPUT || alreadyExploredFlow == dataObject.getFlow()) {
				// In case the signature has already been explored for the same flow, we stop the exploration here
				return;
			} else {
				exploredSignatures.put(dataObject.getSignature(), Flow.INPUT_OUTPUT);
			}
		}
		// Reference objects are candidates for top-level schemas. Non-map references are then inspected for nested types.
		final boolean polymorphicReference = dataObject.isPolymorphicReferenceObject(context);
		if(dataObject.isReferenceObject() || polymorphicReference) {
			// Schema objects are deduplicated by class
			final DataObject schemaCandidate = polymorphicReference
				? new DataObject(dataObject.getJavaClass(), context, dataObject.getFlow())
				: dataObject;
			DataObject schemaObject = schemaObjects.get(schemaCandidate);
			if(schemaObject == null
				|| (schemaObject.getFlow() != Flow.INPUT_OUTPUT && schemaCandidate.getFlow() != schemaObject.getFlow())) {
				if(!schemaCandidate.isMap()) {
					inspectObject(schemaCandidate, true);
				}
			}
			explorePolymorphicHierarchy(schemaCandidate);
		} else if(dataObject.isGenericallyTyped()) {
			// For generic containers, traverse their type arguments in context (e.g., List<Foo<T>>).
			if(dataObject.getGenericNameToTypeMap() != null) {
				for(final Map.Entry<String, Type> entry : dataObject.getGenericNameToTypeMap().entrySet()) {
					final DataObject genericObject = new DataObject(dataObject.getContextualType(entry.getValue()),
						context, dataObject.getFlow());
					exploreDataObject(genericObject);
				}
			}
			// The item of a generic array is not part of the type arguments.
			if(dataObject.getArrayItemDataObject() != null) {
				exploreDataObject(dataObject.getArrayItemDataObject());
			}
			inspectObject(dataObject, false);
		} else if(dataObject.isJavaArray()) {
			// Traverse array item type.
			exploreDataObject(dataObject.getArrayItemDataObject());
		}
	}

	// The schemas of a hierarchy reference each other: all of them must be in the schema section
	private void explorePolymorphicHierarchy(final DataObject dataObject) {
		final PolymorphicHierarchy hierarchy = context.getPolymorphicHierarchy(dataObject.getJavaClass());
		if(hierarchy != null) {
			exploreDataObject(new DataObject(hierarchy.getRoot(), context, dataObject.getFlow()));
			for(final Class<?> subType : hierarchy.getSubTypes().values()) {
				exploreDataObject(new DataObject(subType, context, dataObject.getFlow()));
			}
		}
	}

	/**
	 * Inspect fields and accessor methods of a complex object to discover nested types that should
	 * be included in the schema section.
	 */
	private void inspectObject(final DataObject explored, boolean forSchema) {
		// Enums or already "complete" nodes do not require further traversal.
		if(explored.getJavaClass().isEnum() ||
			explored.getOpenApiResolvedType().isCompleteNode()) {
			DataObject alreadyExisting = schemaObjects.get(explored);
			if(alreadyExisting == null) {
				schemaObjects.put(explored, explored);
			} else {
				alreadyExisting.setFlow(Flow.INPUT_OUTPUT);
			}
			return;
		}
		safeLogObjectInspection(explored);
		List<ChildObject> childProperties = BeanDefinitionUtils.getPropertyObjectsToDocument(explored, context);
		for(ChildObject child : childProperties) {
			if(child.getBeanDefinition().compatibleWithFlow(explored.getFlow())) {
				exploreDataObject(child.getDataObject());
			}
		}
		if(forSchema) {

			DataObject alreadyExisting = schemaObjects.get(explored);
			if(alreadyExisting == null) {
				schemaObjects.put(explored, explored);
				explored.setChildObjects(childProperties);
			} else {
				// We are exploring it for a different flow. Merging / updating the properties.
				Map<String, ChildObject> newChildsMap = childProperties.stream()
					.collect(Collectors.toMap(ChildObject::getName, p -> p, (a, b) -> a, LinkedHashMap::new));
				for(ChildObject existingChild : alreadyExisting.getChildObjects()) {
					ChildObject correspondingChild = newChildsMap.remove(existingChild.getName());
					if(correspondingChild != null) {
						existingChild.mergeWithFlow(explored.getFlow(), correspondingChild.getBeanDefinition());
					}
				}
				for(ChildObject orphanNewChild : newChildsMap.values()) {
					alreadyExisting.getChildObjects().add(orphanNewChild);
				}
				alreadyExisting.setFlow(Flow.INPUT_OUTPUT);
			}
		}
	}

	private void safeLogObjectInspection(DataObject explored) {
		try {
			if(context.getLogger().isDebugEnabled()) {
				// System.out.println("Inspect object " + explored.getJavaClass().getSimpleName() + " - " + explored.getFlow() + " ("
				// + explored.getJavaClass().getCanonicalName() + ")");
				context.getLogger()
					.debug("Inspect object " + explored.getJavaClass().getSimpleName() + " - " + explored.getFlow() + " ("
						+ explored.getJavaClass().getCanonicalName() + ")");
			}
		} catch(Exception e) {
			context.getLogger().error("Cannot log object inspection", e);
		}

	}

	/**
	 * All collected tags (in insertion order).
	 */
	public Collection<Tag> getTags() {
		return tags;
	}

	/**
	 * Tags sorted using their natural ordering.
	 */
	public Collection<Tag> getSortedTags() {
		return tags.stream().sorted().collect(Collectors.toList());
	}

	/**
	 * All schema objects that will be emitted in the components/schemas section.
	 */
	public Collection<DataObject> getSchemaObjects() {
		return schemaObjects.values();
	}

	/**
	 * Map of all security schemes defined in the tags.
	 */
	public Map<String, SecurityScheme> getSecuritySchemes() {
		return securitySchemes;
	}

	/**
	 * Lookup map for quickly retrieving a {@link DataObject} from a Java class.
	 */
	public Map<Class, DataObject> getClassToSchemaObject() {
		return classToSchemaObject;
	}

	/**
	 * Compute short, human-friendly schema reference names for all {@link DataObject}s and ensure uniqueness.
	 * <p>
	 * Strategy:
	 * - Iterate schema objects in deterministic order (by canonical class name) for stable outputs.
	 * - Prefer simple class name; if already taken, append an incrementing suffix ("_1", "_2", ...).
	 * - Maintain an index for quick class-to-schema mapping.
	 */
	public void resolveSchemaReferenceNames() {
		// Collect all short names in the schema section
		final Set<String> referenceNames = new HashSet<>();
		// Deterministic order ensures stable naming (important for diffs and client generation).
		final List<DataObject> orderedSchemaObjects = schemaObjects.values().stream()
			.sorted(Comparator.comparing(o -> o.getJavaClass().getCanonicalName())).collect(Collectors.toList());

		for(final DataObject object : orderedSchemaObjects) {
			final String basicShortName = object.getJavaClass().getSimpleName();
			String shortName = basicShortName;
			if(!referenceNames.contains(shortName)) {
				object.setSchemaReferenceName(shortName);
				referenceNames.add(shortName);
				classToSchemaObject.put(object.getJavaClass(), object);
			} else {
				int i = 1;
				while(referenceNames.contains(shortName)) {
					shortName = basicShortName + "_" + i;
					i++;
				}
				object.setSchemaReferenceName(shortName);
				referenceNames.add(shortName);
				classToSchemaObject.put(object.getJavaClass(), object);
			}
		}
	}

	public OpenApiTypeResolver getOpenApiTypeResolver() {
		return openApiTypeResolver;
	}

	public ApiConfiguration getApiConfiguration() {
		return apiConfiguration;
	}

	public ApiContext getContext() {
		return context;
	}

	public boolean hasJavadocMap() {
		return javadocMap != null;
	}

	public Map<String, ClassDocumentation> getJavadocMap() {
		return javadocMap;
	}

}
