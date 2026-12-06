package io.github.kbuntrock;

import io.github.classgraph.ClassGraph;
import io.github.classgraph.ScanResult;
import io.github.kbuntrock.configuration.*;
import io.github.kbuntrock.configuration.library.TagAnnotation;
import io.github.kbuntrock.context.ApiContext;
import io.github.kbuntrock.context.ProjectContext;
import io.github.kbuntrock.model.Tag;
import io.github.kbuntrock.reflection.AdditionalSchemaLibrary;
import io.github.kbuntrock.resources.endpoint.account.AccountController;
import io.github.kbuntrock.resources.endpoint.annotation.AnnotatedController;
import io.github.kbuntrock.resources.endpoint.collection.CollectionController;
import io.github.kbuntrock.resources.endpoint.collision.FirstEndpoint;
import io.github.kbuntrock.resources.endpoint.collision.SecondEndpoint;
import io.github.kbuntrock.resources.endpoint.enumeration.*;
import io.github.kbuntrock.resources.endpoint.error.SameOperationController;
import io.github.kbuntrock.resources.endpoint.file.FileUploadController;
import io.github.kbuntrock.resources.endpoint.file.StreamResponseController;
import io.github.kbuntrock.resources.endpoint.explicitstatus.ExplicitStatusController;
import io.github.kbuntrock.resources.endpoint.generic.*;
import io.github.kbuntrock.resources.endpoint.header.MultipartFileWithHeaderController;
import io.github.kbuntrock.resources.endpoint.ignore.JsonIgnoreController;
import io.github.kbuntrock.resources.endpoint.interfacedto.InterfaceController;
import io.github.kbuntrock.resources.endpoint.issues.Issue138;
import io.github.kbuntrock.resources.endpoint.issues.Issue246;
import io.github.kbuntrock.resources.endpoint.issues.Issue247;
import io.github.kbuntrock.resources.endpoint.issues.Issue262;
import io.github.kbuntrock.resources.endpoint.issues.issue382.Issue382;
import io.github.kbuntrock.resources.endpoint.issues.issue412.Issue412Controller;
import io.github.kbuntrock.resources.endpoint.issues.issue413.Issue413Controller;
import io.github.kbuntrock.resources.endpoint.jackson.JacksonJsonPropertyController;
import io.github.kbuntrock.resources.endpoint.map.MapController;
import io.github.kbuntrock.resources.endpoint.multipartformdata.MultipartFormDataController;
import io.github.kbuntrock.resources.endpoint.nesting.NestedDtosController;
import io.github.kbuntrock.resources.endpoint.jspecify.JSpecifyController;
import io.github.kbuntrock.resources.endpoint.nullable.NullableController;
import io.github.kbuntrock.resources.endpoint.nullable.NullableGettersSettersController;
import io.github.kbuntrock.resources.endpoint.number.NumberController;
import io.github.kbuntrock.resources.endpoint.operation.MultipleHeadersOnSameOperation;
import io.github.kbuntrock.resources.endpoint.operation.MultipleProducedContentTypes;
import io.github.kbuntrock.resources.endpoint.operation.MultipleProducedContentTypesParameterIncoherence;
import io.github.kbuntrock.resources.endpoint.operationfilter.OperationFilterController;
import io.github.kbuntrock.resources.endpoint.pathcollision.PathCollisionController;
import io.github.kbuntrock.resources.endpoint.path.SpringPathEnhancementOneController;
import io.github.kbuntrock.resources.endpoint.path.SpringPathEnhancementTwoController;
import io.github.kbuntrock.resources.endpoint.queryparam.*;
import io.github.kbuntrock.resources.endpoint.recursive.*;
import io.github.kbuntrock.resources.endpoint.schemarequiredmode.SchemaRequiredModeController;
import io.github.kbuntrock.resources.endpoint.spring.OptionalController;
import io.github.kbuntrock.resources.endpoint.spring.ResponseEntityController;
import io.github.kbuntrock.resources.endpoint.spring.ResponseEntityUnparametrizedController;
import io.github.kbuntrock.resources.endpoint.standaloneapiresponse.StandaloneApiResponseController;
import io.github.kbuntrock.resources.endpoint.defaultresponse.DefaultResponseController;
import io.github.kbuntrock.resources.endpoint.standalonerequestbody.StandaloneRequestBodyController;
import io.github.kbuntrock.resources.endpoint.time.TimeController;
import io.github.kbuntrock.resources.endpoint.customresponsetype.CustomResponseTypeSpringController;
import io.github.kbuntrock.resources.endpoint.uuid.UuidController;
import io.github.kbuntrock.resources.endpoint.voidfiledownload.VoidFileDownloadController;
import io.github.kbuntrock.resources.implementation.account.AccountControllerImpl;
import io.github.kbuntrock.utils.OpenApiTypeResolver;
import io.github.kbuntrock.yaml.YamlWriter;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugin.logging.Log;
import org.apache.maven.project.MavenProject;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.util.DigestUtils;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.*;

public class SpringClassAnalyserTest extends AbstractTest {

	private MavenProject createBasicMavenProject() {
		final MavenProject mavenProjet = new MavenProject();
		mavenProjet.setName("My Project");
		mavenProjet.setVersion("10.5.36");
		mavenProjet.setFile(new File(new File("pom.xml").getAbsolutePath()));
		return mavenProjet;
	}

	private DocumentationMojo createBasicMojo(final String... apiLocation) {
		final DocumentationMojo mojo = createDocumentationMojo();
		final ApiConfiguration apiConfiguration = new ApiConfiguration();
		apiConfiguration.setAttachArtifact(false);
		apiConfiguration.setLocations(Arrays.asList(apiLocation));
		apiConfiguration.setDefaultProduceConsumeGuessing(false);
		apiConfiguration.setOperationId("{method_name}");
		apiConfiguration.setLoopbackOperationName(false);
		apiConfiguration
			.setTagAnnotations(Collections.singletonList(TagAnnotation.SPRING_MVC_REQUEST_MAPPING.getAnnotationClassName()));
		mojo.setTestMode(true);
		mojo.setApis(Collections.singletonList(apiConfiguration));
		mojo.setProject(createBasicMavenProject());
		return mojo;
	}

	private File createTestFile() throws IOException {
		return Files.createTempFile("openapi_test_", ".yml").toFile();
	}

	@Test
	public void multiple_genericity() throws MojoFailureException, MojoExecutionException, IOException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestOne.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nested_genericity() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestTwo.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_wrapped_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestThree.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_typed_wrapped_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestFour.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_list_long() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestFive.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_extends() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestSix.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_extends_class_in_parameter() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestSeven.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	/**
	 * A different way to achieve almost the same output than the previous test
	 *
	 * @throws MojoFailureException
	 * @throws IOException
	 * @throws MojoExecutionException
	 */
	@Test
	public void genericity_extends_class_in_parameter_v2() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestEight.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_reference_self_class() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestNine.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_cross_reference() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestTen.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_cross_reference_in_super_constructor()
		throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestTwelve.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void genericity_in_super_constructor() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericityTestEleven.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_89() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue89.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/issue89"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_95() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue95.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/issue95"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void file_upload() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(FileUploadController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void stream_download() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(StreamResponseController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_1() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration1Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_2() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration2Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_3() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration3Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_4() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration4Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_5() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration5Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enumeration_test_6() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TestEnumeration6Controller.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void time_objects() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(TimeController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void map_objects() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(MapController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	/**
	 * Two operations on the same http verb + path
	 *
	 * @throws MojoFailureException
	 * @throws IOException
	 */
	@Test
	public void error_same_operation() throws MojoExecutionException, MojoFailureException, IOException {

		final DocumentationMojo mojo = createBasicMojo(SameOperationController.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
		Mockito.verify(mojo.getContext().getLogger())
			.warn(
				"More than one operation with a common content type mapped on GET : /api/same-operation in tag SameOperationController");
		Mockito.verify(mojo.getContext().getLogger(), Mockito.times(2))
			.warn(
				"More than one operation with a common content type mapped on GET : /api/same-operation/v2 in tag SameOperationController");
	}

	@Test
	public void numbers() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(NumberController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void pathEnhancement() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(SpringPathEnhancementOneController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void optional() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(OptionalController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void response_entity() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ResponseEntityController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/spring",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void response_entity_unparametrized() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ResponseEntityUnparametrizedController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/spring",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void interface_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(InterfaceController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/interfacedto",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void pathEnhancementTwo() throws MojoFailureException, IOException, MojoExecutionException {

		final ApiConfiguration apiConfiguration = new ApiConfiguration();
		apiConfiguration.initDefaultValues();
		apiConfiguration.setDefaultProduceConsumeGuessing(false);
		apiConfiguration.setOperationId("{method_name}");
		apiConfiguration.setLoopbackOperationName(false);
		apiConfiguration.setOperationIdHelper(new OperationIdHelper(apiConfiguration.getOperationId()));
		apiConfiguration
			.setTagAnnotations(Collections.singletonList(TagAnnotation.SPRING_MVC_REQUEST_MAPPING.getAnnotationClassName()));

		ProjectContext projectContext = new ProjectContext();
		projectContext.initLogger(Mockito.mock(Log.class));
		projectContext.initClassLoader(SpringClassAnalyserTest.class.getClassLoader());
		projectContext.setProject(createBasicMavenProject());
		ApiContext apiContext = new ApiContext(projectContext, new AdditionalSchemaLibrary());
		apiContext.setApiConfiguration(apiConfiguration);
		final OpenApiTypeResolver openApiTypeResolver = new OpenApiTypeResolver(apiContext);
		apiContext.setOpenApiTypeResolver(new OpenApiTypeResolver(apiContext));
		final JavaClassAnalyser analyser = new JavaClassAnalyser(apiContext, apiConfiguration,
			scanResult(SpringPathEnhancementTwoController.class), openApiTypeResolver);
		final Optional<Tag> tag = analyser.getTagFromClass(SpringPathEnhancementTwoController.class);
		final TagLibrary library = new TagLibrary(apiContext, new HashMap<>());
		library.addTag(tag.get());

		final File generatedFile = createTestFile();

		new YamlWriter(apiContext, apiConfiguration, library).write(generatedFile, library);

		try(final InputStream generatedFileStream = new FileInputStream(generatedFile);
			final InputStream resourceFileStream = this.getClass().getClassLoader()
				.getResourceAsStream("ut/SpringClassAnalyserTest/springPathEnhancementTwo.yml")) {
			final String md5GeneratedHex = DigestUtils.md5DigestAsHex(generatedFileStream);
			final String md5ResourceHex = DigestUtils.md5DigestAsHex(resourceFileStream);

			Assertions.assertEquals(md5ResourceHex, md5GeneratedHex);
		}
	}

	@Test
	public void recursive_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(RecursiveDtoController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void recursive_dto_in_parameter() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(RecursiveDtoInParameterController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_recursive_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericRecursiveDtoController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/recursive",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_recursive_list_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericRecursiveListDtoController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_recursive_interface_list_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(
			GenericRecursiveInterfaceListDtoInParameterController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_recursive_interface_dto() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericRecursiveInterfaceDtoController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generically_typed_controller() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericDataController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void interface_vs_implementation() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo1 = createDocumentationMojo();
		final ApiConfiguration apiConfiguration1 = new ApiConfiguration();
		apiConfiguration1.setAttachArtifact(false);
		apiConfiguration1.setLocations(Collections.singletonList(AccountController.class.getCanonicalName()));
		apiConfiguration1
			.setTagAnnotations(Collections.singletonList(TagAnnotation.SPRING_MVC_REQUEST_MAPPING.getAnnotationClassName()));
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/account",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo1.setJavadocConfiguration(javadocConfig);
		mojo1.setTestMode(true);
		mojo1.setApis(Collections.singletonList(apiConfiguration1));
		mojo1.setProject(createBasicMavenProject());

		final DocumentationMojo mojo2 = createDocumentationMojo();
		final ApiConfiguration apiConfiguration2 = new ApiConfiguration();
		apiConfiguration2.setAttachArtifact(false);
		apiConfiguration2.setLocations(Collections.singletonList(AccountControllerImpl.class.getCanonicalName()));
		apiConfiguration2
			.setTagAnnotations(Collections.singletonList(TagAnnotation.SPRING_REST_CONTROLLER.getAnnotationClassName()));
		apiConfiguration2.setOperationId("{tag_name}.{method_name}");
		final io.github.kbuntrock.configuration.Tag tag = new io.github.kbuntrock.configuration.Tag();
		final Substitution sub = new Substitution();
		sub.setRegex("Impl$");
		sub.setSubstitute("");
		tag.setSubstitutions(Collections.singletonList(sub));
		apiConfiguration2.setTag(tag);
		final JavadocConfiguration javadocConfig2 = new JavadocConfiguration();
		javadocConfig2.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/account",
			"src/test/java/io/github/kbuntrock/resources/implementation/account",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo2.setJavadocConfiguration(javadocConfig2);
		mojo2.setTestMode(true);
		mojo2.setApis(Collections.singletonList(apiConfiguration2));
		mojo2.setProject(createBasicMavenProject());

		final List<File> generated1 = mojo1.documentProject();
		final List<File> generated2 = mojo2.documentProject();
		checkGenerationResult(generated1.get(0), generated2.get(0));
	}

	@Test
	public void white_list_class() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo("io.github.kbuntrock.resources.endpoint");
		// Should filter on NumberController and TimeController
		final List<String> whiteList = new ArrayList<>();
		whiteList.add(".*umberControl.*");
		whiteList.add(".*imeControl.*");
		mojo.getApiConfiguration().setWhiteList(whiteList);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void white_list_class_method() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo("io.github.kbuntrock.resources.endpoint");
		// Should filter on AccountController.invalidateSession
		final List<String> whiteList = new ArrayList<>();
		whiteList.add(".*ccountControl.*#.*lidateSession");
		mojo.getApiConfiguration().setWhiteList(whiteList);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void white_list_method() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(AccountController.class.getCanonicalName());
		// Should filter on AccountController -> 4 methods in it
		final List<String> whiteList = Collections.singletonList("#.*Account");
		mojo.getApiConfiguration().setWhiteList(whiteList);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void white_list_method2() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(AccountController.class.getCanonicalName());
		// Should filter on AccountController -> 4 methods in it
		final List<String> whiteList2 = Collections.singletonList(".*#.*Account");
		mojo.getApiConfiguration().setWhiteList(whiteList2);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void black_list_class() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo("io.github.kbuntrock.resources.endpoint.generic");
		// Should filter on AccountController -> 4 methods in it
		final List<String> blackList = new ArrayList<>();
		blackList.add(".*\\.GenericityTestF.*$");
		blackList.add(".*\\.GenericityTestT.*$");
		blackList.add(".*\\.GenericityTestS.*$");
		blackList.add(".*\\.GenericityTestE.*$");
		blackList.add(".*\\.GenericityTestN.*$");
		blackList.add(".*\\.Issue.*$");
		blackList.add(".*\\.Extends.*$");
		blackList.add(".*\\.MappingObject.*$");
		blackList.add(".*\\.GenericMappingObject.*$");
		blackList.add(".*\\.ActionResource");
		blackList.add(".*\\.GenericDataController");
		mojo.getApiConfiguration().setBlackList(blackList);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void black_list_class_method() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(AccountController.class.getCanonicalName());
		// Should filter on AccountController -> 4 methods in it
		final List<String> blackList = new ArrayList<>();
		blackList.add(".*AccountController#.*Password.*");
		blackList.add(".*AccountController#.*Session.*");
		blackList.add(".*AccountController#isAuthenticated");
		mojo.getApiConfiguration().setBlackList(blackList);

		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void black_list_method() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(AccountController.class.getCanonicalName());
		// Should filter on AccountController -> 4 methods in it
		final List<String> blackList = new ArrayList<>();
		blackList.add("#.*Password.*");
		blackList.add("#.*Session.*");
		blackList.add("#isAuthenticated");
		mojo.getApiConfiguration().setBlackList(blackList);

		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void json_ignore() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(JsonIgnoreController.class.getCanonicalName());

		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void annotated_controller() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(AnnotatedController.class.getCanonicalName());
		mojo.getApis().get(0)
			.setTagAnnotations(Collections.singletonList("io.github.kbuntrock.resources.annotation.MyRestController"));
		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void collection() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(CollectionController.class.getCanonicalName());
		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void package_private() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo("io.github.kbuntrock.resources.endpoint.spring.PackagePrivateResource");
		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void extra_classes() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(CollectionController.class.getCanonicalName());
		mojo.getApis().get(0).setExtraSchemaClasses(Collections.singletonList("io.github.kbuntrock.resources.dto.AccountDto"));
		// The result should be the same as the white list method test
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void name_collision() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(FirstEndpoint.class.getCanonicalName(),
			SecondEndpoint.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void tag_name_collision() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(
			io.github.kbuntrock.resources.endpoint.namecollision.one.MyController.class.getCanonicalName(),
			io.github.kbuntrock.resources.endpoint.namecollision.two.MyController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void enpoint_path_collision() throws MojoFailureException, MojoExecutionException, IOException {

		final DocumentationMojo mojo = createBasicMojo(
			io.github.kbuntrock.resources.endpoint.namecollision.three.MyController.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());

		Mockito.verify(mojo.getContext().getLogger()).warn(
			"More than one operation with a common content type mapped on GET : /api/controller-3/info in tag MyController");
	}

	@Test
	public void jacksonJsonProperty() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(JacksonJsonPropertyController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/jackson",
			"src/test/java/io/github/kbuntrock/resources/dto/jackson"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void optional_unmapping() throws IOException, MojoExecutionException, MojoFailureException {

		final DocumentationMojo mojo = createBasicMojo(
			io.github.kbuntrock.resources.endpoint.optional.object.OptionalController.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_default() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_default_custom_annotation() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setNonNullableAnnotation(Arrays.asList("io.github.kbuntrock.resources.dto.nullable.MyNotNull"));
		commonApiConfiguration.setNullableAnnotation(Arrays.asList("io.github.kbuntrock.resources.dto.nullable.MyNullable"));
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_default_non_nullable() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setDefaultNonNullableFields(true);
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_default_non_nullable_custom_annotation()
		throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setDefaultNonNullableFields(true);
		commonApiConfiguration.setNonNullableAnnotation(Arrays.asList("io.github.kbuntrock.resources.dto.nullable.MyNotNull"));
		commonApiConfiguration.setNullableAnnotation(Arrays.asList("io.github.kbuntrock.resources.dto.nullable.MyNullable"));
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_getters_setters() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableGettersSettersController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nullable_getters_setters_default_non_nullable() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(NullableGettersSettersController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setDefaultNonNullableFields(true);
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void jspecify() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(JSpecifyController.class.getCanonicalName());
		mojo.setApiConfiguration(new CommonApiConfiguration());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void jspecify_default_non_nullable() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(JSpecifyController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setDefaultNonNullableFields(true);
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void query_param_dto_binding() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(QueryParamDtoBindingController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/queryparam",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void model_attribute() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ModelAttributeController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/queryparam",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void schema_description_on_dto_query_param() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(SchemaDescriptionDtoController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/queryparam",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void query_param_flat_mix_nested_dto_binding() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(QueryParamFlatMixNestedDtoBindingController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/queryparam",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void query_param_in_mapping() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(QueryParamInMappingController.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void request_headers() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(MultipartFileWithHeaderController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/header",
			"src/test/java/io/github/kbuntrock/resources/dto"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void uuid() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(UuidController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/uuid"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_parent_bound_by_child() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue144.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/issue144"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_parent_bound_by_child_extrends_interface()
		throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue144ByInterface.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/issue144"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_138() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue138.class.getCanonicalName());

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_246() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(Issue246.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_247() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(Issue247.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_262() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(Issue262.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_263() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo("io.github.kbuntrock.resources.endpoint.issues.issue263");
		mojo.getApis().get(0).setTagAnnotations(Arrays.asList(
			TagAnnotation.SPRING_MVC_REQUEST_MAPPING.getAnnotationClassName(),
			TagAnnotation.SPRING_REST_CONTROLLER.getAnnotationClassName()));
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/issues/issue263"));
		mojo.setJavadocConfiguration(javadocConfig);
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void extends_map() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ExtendsMap.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/extendsMap"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void extends_list() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ExtendsList.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/extendsList"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void extends_list2() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ExtendsListV2.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void object_mapping() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(MappingObject.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/mappingObject"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_object_mapping() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(GenericMappingObject.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/generic",
			"src/test/java/io/github/kbuntrock/resources/dto/genericity/mappingObject"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void generic_object_mapping2() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(ExtendsGenericObjectMap.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void nested_dtos() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(NestedDtosController.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void multipart_formdata() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(MultipartFormDataController.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/multipartformdata",
			"src/test/java/io/github/kbuntrock/resources/dto/multipartformdata"));
		mojo.setJavadocConfiguration(javadocConfig);
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void multiple_content_type() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(MultipleProducedContentTypes.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/operation"));
		mojo.setJavadocConfiguration(javadocConfig);
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void multiple_content_type_parameter_incoherence() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(MultipleProducedContentTypesParameterIncoherence.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/operation"));
		mojo.setJavadocConfiguration(javadocConfig);
		checkGenerationResult(mojo.documentProject());

		Mockito.verify(mojo.getContext().getLogger())
			.warn("Parameters incoherence detected in path /multiple-produced-content-types/ for {\"type\":\"string\"}");
	}

	@Test
	public void multiple_headers_on_same_operation() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(MultipleHeadersOnSameOperation.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/operation"));
		mojo.setJavadocConfiguration(javadocConfig);
		checkGenerationResult(mojo.documentProject());

	}

	@Test
	public void empty_value_query_parameter() throws MojoFailureException, IOException, MojoExecutionException {
		final DocumentationMojo mojo = createBasicMojo(EmptyValueParameterController.class.getCanonicalName());
		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_382() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue382.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/issues/issue382"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_412() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue412Controller.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/issues/issue412"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void issue_413() throws MojoFailureException, IOException, MojoExecutionException {

		final DocumentationMojo mojo = createBasicMojo(Issue413Controller.class.getCanonicalName());
		final JavadocConfiguration javadocConfig = new JavadocConfiguration();
		javadocConfig.setScanLocations(Arrays.asList("src/test/java/io/github/kbuntrock/resources/endpoint/issues/issue413"));
		mojo.setJavadocConfiguration(javadocConfig);

		checkGenerationResult(mojo.documentProject());

		Mockito.verify(mojo.getContext().getLogger()).warn("A SecurityScheme without a name has been discarded.");
	}

	@Test
	public void schema_required_mode() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(SchemaRequiredModeController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void explicit_status_response_no_duplicate() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(ExplicitStatusController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void default_api_response_does_not_override_success_response()
		throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(DefaultResponseController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void standalone_api_response_annotation() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(StandaloneApiResponseController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void void_file_download_documented_with_api_response()
		throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(VoidFileDownloadController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void custom_response_type_annotation() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(CustomResponseTypeSpringController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setCustomResponseTypeAnnotation("io.github.kbuntrock.resources.endpoint.jaxrs.ResponseType");
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void custom_response_type_annotation_not_configured()
		throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(CustomResponseTypeSpringController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void standalone_request_body_annotation() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(StandaloneRequestBodyController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void path_collision_repro() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(PathCollisionController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void operation_include_annotation_filter() throws MojoExecutionException, MojoFailureException, IOException {
		final DocumentationMojo mojo = createBasicMojo(OperationFilterController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setWhiteListOnAnnotations(
			Collections.singletonList("io.github.kbuntrock.resources.endpoint.operationfilter.MyPublicApi"));
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void operation_include_annotation_filter_unset() throws MojoExecutionException, MojoFailureException, IOException {
		// No whiteListOnAnnotations configured at all: both endpoints must still be documented,
		// proving the filter is fully opt-in and doesn't affect existing configurations.
		final DocumentationMojo mojo = createBasicMojo(OperationFilterController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void operation_marker_annotation() throws MojoExecutionException, MojoFailureException, IOException {
		// Unlike operation_include_annotation_filter, nothing is excluded here: both endpoints must be
		// documented, but only the one carrying @MyPublicApi gets the x-public-api marker.
		final DocumentationMojo mojo = createBasicMojo(OperationFilterController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setPublicApiAnnotations(
			Collections.singletonList("io.github.kbuntrock.resources.endpoint.operationfilter.MyPublicApi"));
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	@Test
	public void default_errors_for_public_apis() throws MojoExecutionException, MojoFailureException, IOException {
		// defaultErrors must land on every operation regardless of the public-API marker, exactly as
		// if defaultErrorsForPublicApis didn't exist: both /public and /internal get 500.
		// defaultErrorsForPublicApis is layered on top, only for operations recognized as public API:
		// only /public also gets 429.
		final DocumentationMojo mojo = createBasicMojo(OperationFilterController.class.getCanonicalName());
		final CommonApiConfiguration commonApiConfiguration = new CommonApiConfiguration();
		commonApiConfiguration.setPublicApiAnnotations(
			Collections.singletonList("io.github.kbuntrock.resources.endpoint.operationfilter.MyPublicApi"));
		commonApiConfiguration.setDefaultErrors("{\"500\": {\"description\": \"Unexpected error\"}}");
		commonApiConfiguration.setDefaultErrorsForPublicApis("{\"429\": {\"description\": \"Too Many Requests\"}}");
		mojo.setApiConfiguration(commonApiConfiguration);

		checkGenerationResult(mojo.documentProject());
	}

	private ScanResult scanResult(Class<?> clazz) {
		return new ClassGraph()
			.enableMethodInfo()
			.enableClassInfo()
			.enableAnnotationInfo()
			.ignoreClassVisibility()
			.ignoreMethodVisibility()
			.ignoreParentClassLoaders()
			.acceptClasses(clazz.getCanonicalName())
			.addClassLoader(SpringClassAnalyserTest.class.getClassLoader())
			.scan();

	}

}
