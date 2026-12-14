---
sidebar_position: 2
sidebar_label: Configuration
---

# ⚙️ Configuration

## outputDirectory

- Type: `string`
- Default value: `${project.build.directory}`

Directory where the documents will be generated.

```xml
<configuration>
	<outputDirectory>${project.build.directory}/somewhere</outputDirectory>
</configuration>
```

## apiConfiguration

- Type: `configuration section`
- Required: `false`

General configuration section for documented APIs. Will be applied to each generated spec file. Most of the configuration done here can be overrided locally for a specific doc file.

```xml
<configuration>
	<apiConfiguration>
		[...]
	</apiConfiguration>
</configuration>
```

### library

- Type: `string`
- Default value: `SPRING_MVC`

Annotation library to use.

Values can be: 
* `SPRING_MVC`
* `JAVAX_RS` (value JAXRS is also accepted)
* `JAKARTA_RS`

```xml
<library>JAVAX_RS</library>
```

### tagAnnotations

:::warning
Not relevant if a `JAVAX_RS` or `JAKARTA_RS` is used.
:::

- Type: `string list`
- Default value: `RestController`

Tells the plugin which annotations are declaring a REST controller class.

Values can be: 
* `RestController`
* `RequestMapping`

```xml
<tagAnnotations>
	<annotation>RequestMapping</annotation>
</tagAnnotations>
```

:::tip
If several annotations are declared, a class only need one to be documented.
:::

### attachArtifact

- Type : `boolean`
- Default value : `true`

Attach the generated document as a maven artifact during the "install" phase.

```xml
<attachArtifact>false</attachArtifact>
```

:::info
The generated filename will be used as classifier. Example : 'my-projet-0.35.0-SNAPSHOT-spec-open-api.yml'
:::

### defaultSuccessfulOperationDescription

- Type: `string`
- Default value: `successful operation`

Default success description if no javadoc is found.

```xml
<defaultSuccessfulOperationDescription>Great success my friends!</defaultSuccessfulOperationDescription>
```

### defaultNonNullableFields

- Type: `boolean`
- Default value: `false`

If true, all fields without an explicit indication (annotation or optionally wrapped) are considered "required".

[JSpecify](https://jspecify.dev/) nullness scopes take precedence over this setting. A field without a nullable / non nullable annotation is:
- **required** if its closest scope (getter or setter method, declaring class, enclosing class, package or module) is annotated with `org.jspecify.annotations.NullMarked`;
- **not required** if its closest scope is annotated with `org.jspecify.annotations.NullUnmarked`.

### nonNullableAnnotation

- Type : `string list`
- Required: `false`

List of annotations defining **required** fields. If present, override the following default values:
- jakarta.validation.constraints.NotNull
- jakarta.validation.constraints.NotBlank
- jakarta.validation.constraints.NotEmpty
- javax.validation.constraints.NotNull
- javax.validation.constraints.NotBlank
- javax.validation.constraints.NotEmpty
- org.jspecify.annotations.NonNull

### nullableAnnotation

- Type : `string list`
- Required: `false`

List of annotations defining **non required** fields. If present, override the following default values:
- jakarta.annotation.Nullable
- javax.annotation.Nullable
- org.jspecify.annotations.Nullable

### pathEnhancement

- Type: `boolean`
- Default value: `true`

Apply a path "fix" (done automatically by spring) between paths declared by the class and the method.
Add a "/" between two values if there is no separator. 
Add a "/" at the beginning of the path if there is no.

ex: "api" + "status" will give the following path : "/api/status".

```xml
<pathEnhancement>false</pathEnhancement>
```

### pathPrefix

- Type: `string`
- Default value: empty

Apply a prefix to all path urls (since it's possible for a webapp to prefix any url in a way not known by the plugin).

```xml
<pathPrefix>/v1</pathPrefix>
```

### operationId

- Type: `string`
- Default value: `{class_name}.{method_name}`

Way of generating the operation id for an endpoint (openapi specification tells this id must be unique in the document).
"Places holders" allows to use values found during the scan of the project:
* `{class_name}` : java class name
* `{tag_name}` : endpoint tag (see documentation about possible configuration on the class name to generate a custom tag name)
* `{method_name}` : java method name

:::warning
Reminder : According to openapi specification, the operation id must be unique in the document.
:::

```xml
<operationId>{tag_name}-{method_name}</operationId>
```

### defaultProduceConsumeGuessing

- Type: `boolean`
- Default value: `true`

Configure a default value which will be written in the return "mime type" section if no precise indication is given in the code.
Values will be :
* `text/plain` : if the openapi return type is a `string`
* `application/json` : for other return types

```xml
<defaultProduceConsumeGuessing>false</defaultProduceConsumeGuessing>
```

### loopbackOperationName

- Type : `boolean`
- Default value: `true`

If true, insert this extension attribute with the java method name (see https://loopback.io/doc/en/lb4/Decorators_openapi.html).

:::info
Some tools will use this value. For example, ng-openapi-gen (https://github.com/cyclosproject/ng-openapi-gen) will generate the typescript method names based on this value if it exists.
:::

```xml
<loopbackOperationName>false</loopbackOperationName>
```

### whiteList

- Type: `string list`
- Required: `false`

Define a white list of classes / methods / both which are autorised to be documented.
Each entry is divided in 3 parts
- left : class regex
- separator : #, used only to split the left and right part
- right : method regex 

:::info
It is the class canonical name (with package) which is given to the regex pattern matcher.
:::

It is not mandatory to fill both entry parts. See the following examples.

```xml
<whiteList>
	<entry>io.github.kbuntrock.AccountController#getCurrentUser</entry> <!-- Precise: only the method getCurrentUser in the AccountController class are authorized to be documented by this rule -->
	<entry>#.*Session$</entry> <!-- All methods ending with the word Session are authorized to be documented by this rule -->
	<entry>.*Monitoring.*</entry> <!-- All classes with the word "Monitoring" are authorized to be documented by this rule -->
</whiteList>
```

### blackList

- Type: `string list`
- Required: `false`

Define a black list of classes / methods / both which are autorised to be documented.
Each entry is divided in 3 parts
- left : class regex
- separator : #, used only to split the left and right part
- right : method regex 

:::info
It is the class canonical name (with package) which is given to the regex pattern matcher.
:::

It is not mandatory to fill both entry parts. See the following examples.

```xml
<blackList>
	<entry>io.github.kbuntrock.AccountController#getCurrentUser</entry> <!-- Very precise. Only the method getCurrentUser in the AccountController class is banned from the documentation by this rule -->
	<entry>#.*Session$</entry> <!--  All methods ending with the word Session are banned from the documentation by this rule -->
	<entry>.*Monitoring.*</entry> <!-- All classes with the word "Monitoring" are banned from the documentation by this rule -->
</blackList>
```

### whiteListOnAnnotations

- Type : `string list`
- Required: `false`

Annotation-driven counterpart to [`whiteList`](#whitelist): when set to a non-empty list of
annotation fully-qualified names, an operation (a single HTTP method on a controller) is only
documented if the underlying Java method carries at least one of these annotations. This lets a
codebase that marks its intentionally-public surface with its own annotation (for example a custom
`@PublicApi`) generate a spec scoped to exactly that surface, the same way annotation-driven runtime
generators (springdoc, etc.) already do.

When left unset or empty (the default), every operation the plugin would otherwise document is
included, unchanged - same as an empty `whiteList`, this configuration is entirely opt-in and has no
effect on existing setups.

```xml
<whiteListOnAnnotations>
	<annotation>com.mycompany.annotations.PublicApi</annotation>
</whiteListOnAnnotations>
```

### freeFields

- Type : `string`

Allow to add some documentation values which can not be filled by the project code scanning. Overriding the documentation name and it's version is possible. By default, it is the project name and version.
Adding extra elements in the "schemas" section is also possible.

:::tip
It is possible to configure a json string, or a path to a json file (path is relative to the project base directory).
:::

```xml
<freeFields>
{
  "info": {
    "title": "This is a title",
    "description": "This is a sample server.",
    "termsOfService": "http://example.com/terms/",
    "contact": {
      "name": "API Support",
      "url": "http://www.example.com/support",
      "email": "support@example.com"
    },
    "license": {
      "name": "Apache 2.0",
      "url": "https://www.apache.org/licenses/LICENSE-2.0.html"
    }
  },
  "servers": [
    {
      "url": "https://development.test.com/v1",
      "description": "Development server"
    }
  ],
  "security": [
    {
      "jwt": []
    }
  ],
  "externalDocs": {
    "description": "Find more info here",
    "url": "https://example.com"
  },
  "components": {
	"responses": {
      "NotFound": {
        "content": {
          "application/json": {
            "schema": {
              "$ref": "#/components/schemas/Error"
            }
          }
        },
        "description": "The specified resource was not found"
      },
      "Unauthorized": {
        "content": {
          "application/json": {
            "schema": {
              "$ref": "#/components/schemas/Error"
            }
          }
        },
        "description": "Unauthorized"
      }
    },
    "schemas": {
      "Error": {
        "description": "An error object",
        "properties": {
          "code": {
            "description": "A technical error code",
            "type": "string"
          },
          "message": {
            "description": "A human readable error message",
            "type": "string"
          }
        },
        "required": [
          "code",
          "message"
        ],
        "type": "object"
      }
    },
    "securitySchemes": {
      "jwt": {
        "type": "http",
        "scheme": "bearer",
        "bearerFormat": "JWT"
      }
    }
  }
}
</freeFields>
```

### defaultErrors

- Type : `json string`

Add an error section to every operation generated in the documentation. Can reference elements declared in the "freeFields" configuration.

```xml
<defaultErrors>
{
  "401": {
    "$ref": "#/components/responses/Unauthorized"
  },
  "404": {
    "$ref": "#/components/responses/NotFound"
  }
}
</defaultErrors>
```

### defaultErrorsForPublicApis

- Type : `json string`

Same format and merging behavior as [`defaultErrors`](#defaulterrors), but layered on top of it and
only for operations recognized as public API (see
[`publicApiAnnotations`](#publicapiannotations) /
[`whiteListOnAnnotations`](#whitelistonannotations)) - useful for platform-wide concerns (gateway
auth, rate limiting) that only apply to the public-facing surface. `defaultErrors` itself still
applies to every operation unconditionally, regardless of this configuration; an entry here can add
a new status code or override one `defaultErrors` already set, for public operations only.

```xml
<defaultErrorsForPublicApis>
{
  "429": {
    "$ref": "#/components/responses/TooManyRequests"
  }
}
</defaultErrorsForPublicApis>
```

### securitySchemes

- Type : `json string`

Raw JSON object merged wholesale into `components.securitySchemes`. Scheme definitions are often
built at runtime from application configuration (token URLs, which OAuth flows are enabled) rather
than declared on an annotated class, so there's nothing for `@SecurityScheme`/`@SecuritySchemes`
scanning to find in that case - this configuration lets the project supply the scheme definitions
it already knows at build time instead. Merged on top of (and can override) anything discovered via
annotation scanning.

```xml
<securitySchemes>
{
  "OAUTH2": {
    "type": "oauth2",
    "flows": {
      "clientCredentials": {
        "tokenUrl": "https://example.com/oauth/token"
      }
    }
  }
}
</securitySchemes>
```

### tag

- Type: `section`
- Required: `false`

Section defining tag configuration. We will find there the following sub-sections

#### substitutions

Define a substitution list to adapt the tag name, based on the class name.

A substitution accept two parameters:
* `regex` : value to find (regex format)
* `substitute` : the replacement value

If several substitutions are configured, they will be applied sequentially.

Ex: The class name "IImportUserController" with the following configuration:

```xml
<substitutions>
	<sub>
		<regex>^I</regex>
		<substitute></substitute>
	</sub>
	<sub>
		<regex>Controller$</regex>
		<substitute>Webservice</substitute>
	</sub>
	<sub>
		<!-- Split with a space each time an uppercase character is found -->
		<regex>(?&lt;!^)[A-Z]</regex>
		<substitute xml:space="preserve"> $0</substitute>
	</sub>
</substitutions>
```

Will give the tag name : "Import User Webservice"

### extraSchemaClasses

- Type: `string list`
- Required: `false`

Define a list of java objects not referenced by a documented endpoint, but which will still be included in the schema section

```xml
<extraSchemaClasses>
	<class>io.github.kbuntrock.TechnicalExceptionDto</class>
	<class>io.github.kbuntrock.SecurityExceptionDto</class>
</extraSchemaClasses>
```

### customResponseTypeAnnotation

- Type : `string`
- Required : `false`

Canonical name of an annotation defined in your project. It will allow you to override the response type of an endpoint.
It is supported for Spring MVC, JAX-RS and Jakarta REST projects. It is useful, for instance, for:

- JAX-RS or Jakarta REST methods returning the "Response" class (this class can't be generically typed);
- methods returning `void` and writing their body directly into the response (e.g. a file download through
  `HttpServletResponse`): without the annotation, such a method is documented without any response content.

```xml
<customResponseTypeAnnotation>io.github.kbuntrock.resources.endpoint.jaxrs.ResponseType</customResponseTypeAnnotation>
```

This annotation have to implement a function "Class value()".

Example: 

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ResponseType {

	Class value();

}
```

And then you can use it like this:

```java
@ResponseType(AccountDto.class)
@GET
@Path("/getAccount")
public Response getAccount() {
	// ...
}
```

Spring MVC file download returning `void`: the annotation type is documented, using the endpoint `produces` media
type (a `byte[]` is documented as `type: string`, `format: binary`).

```java
@ResponseType(byte[].class)
@GetMapping(value = "/files/{id}", produces = "application/octet-stream")
public void download(@PathVariable String id, HttpServletResponse response) throws IOException {
	// write the file into response.getOutputStream()
}
```

```yaml
responses:
  "200":
    description: successful operation
    content:
      application/octet-stream:
        schema:
          type: string
          format: binary
```

The same endpoint can also be documented with the Swagger `@ApiResponse` / `@Content` annotations, without any plugin
configuration: see [Documenting a file download from a `void` method](./advanced_topics/swagger_annotations.md#documenting-a-file-download-from-a-void-method).

### openapiModels

- Type : `string`
- Required : `false`

Relative path to a custom openapi model definitions yaml file.
Entries can override entries of the default file: https://github.com/kbuntrock/openapi-maven-plugin/blob/dev/openapi-maven-plugin/src/main/resources/openapi-model.yml

**Must be used in conjunction with modelsAssociations**

### modelsAssociations

- Type : `string`
- Required : `false`

Relative path to a custom yaml file defining the association between java class and openapi models.
Entries can override entries of the default file: https://github.com/kbuntrock/openapi-maven-plugin/blob/dev/openapi-maven-plugin/src/main/resources/model-association.yml

Entries are divided in two groups:
- equality: require class equality
- assignability: require class assignability (`isAssignableFrom(Class<?> cls)`)

### enumListDescriptionEnabled

- Type : `boolean`
- Default value: `true`

Write a list of all the enumeration "value / description" couples in the global enumeration description.

Example:

```yaml
components:
  schemas:
    Authority:
      description: |
        Permissions of a user
          * `ACCESS_APP` - Has the right to access the application
          * `READ_USER` - Can read user informations
          * `UPDATE_USER` - Can update user informations
      type: integer
      format: int32
      enum:
        - ACCESS_APP
        - READ_USER
        - UPDATE_USER
```

### enumNameExtensionEnabled

- Type : `boolean`
- Default value: `true`

Enable an "unofficial" extension to add enumeration names to the documentation. Useful for code generation.

:::note
See https://openapi-generator.tech/docs/templating/#all-generators-core
:::

Example:

```yaml
components:
  schemas:
    Authority:
      description: Permissions of a user
      type: integer
      format: int32
      enum:
        - 1000
        - 2000
        - 3000
      x-enum-varnames:
        - ACCESS_APP
        - READ_USER
        - UPDATE_USER
```

### enumNameExtensionValue

- Type : `string`
- Default value: `x-enum-varnames`

Value to use for the enumeration name extension.

### enumDescriptionExtensionEnabled

- Type : `boolean`
- Default value: `true`

Enable an "unofficial" extension to add enumeration description to the documentation. Useful for code generation.

:::note
See https://openapi-generator.tech/docs/templating/#all-generators-core
:::

Example:

```yaml
components:
  schemas:
    Authority:
      description: Permissions of a user
      type: integer
      format: int32
      enum:
        - 1000
        - 2000
        - 3000
      x-enum-descriptions:
        - Has the right to access the application
        - Can read user informations
        - Can update user informations
```

### enumNameExtensionValue

- Type : `string`
- Default value: `x-enum-descriptions`

Value to use for the enumeration description extension.

### useProjectDescription

- Type : `boolean`
- Default value: `false`

Use the maven project description as the OpenAPI doc description. The description is inherited from parent pom.xml if not locally defined.

### hiddenAnnotations

- Type : `string list`
- Required: `false`

You can configure which annotations trigger the exclusion of API elements/endpoints from the generated documentation.
The configuration accepts an array of annotation fully-qualified names.
If present, override the following default values:

- io.swagger.v3.oas.annotations.Hidden
- springfox.documentation.annotations.ApiIgnore
- org.eclipse.microprofile.openapi.annotations.Hidden

### jacksonPolymorphism

- Type: `string`
- Default value: `NONE`

How a class hierarchy annotated with `@JsonTypeInfo(use = NAME, include = PROPERTY)` and `@JsonSubTypes` is documented. Interfaces and other `@JsonTypeInfo` configurations are always documented as regular classes.

Values can be:
* `NONE`: the hierarchy is documented as regular classes
* `ALL_OF`: the parent holds the `discriminator` and each sub-type extends it with `allOf`, see [Models with Polymorphism Support](https://spec.openapis.org/oas/v3.0.3#models-with-polymorphism-support). A `mapping` entry is written only for a type id which is not the name of its schema.
* `ONE_OF`: the parent is the `oneOf` of its sub-types, which are standalone schemas, see [Discriminator Object](https://spec.openapis.org/oas/v3.0.3#discriminator-object). A parent which can be instantiated is documented as a regular class.

When a class of the hierarchy is referenced with type arguments, the schema is always built from the raw class, whatever these type arguments are: the corresponding type variables are documented as empty schemas, and each sub-type schema is built from its own class.

```xml
<jacksonPolymorphism>ONE_OF</jacksonPolymorphism>
```

### publicApiAnnotations

- Type : `string list`
- Required: `false`

When set to a non-empty list of annotation fully-qualified names, every documented operation whose
underlying Java method carries at least one of these annotations gets an `x-public-api: true`
extension written onto it in the generated spec. Operations that don't match get no such field at
all (never `false`), so the marker is only ever present where it's true.

Unlike [`whiteListOnAnnotations`](#whitelistonannotations), this never excludes anything from the
documentation - it only tags a single, complete spec so a human or a tool (for example a Spectral
rule) can tell public operations apart from internal ones without cross-referencing the source code.

When either `whiteListOnAnnotations` or `publicApiAnnotations` is configured (whichever one
applies), an operation's own `@Operation(tags = {...})` override is also only honored for operations
recognized as public API this way; otherwise the existing class-based tag is used, same as if
neither parameter were configured.

```xml
<publicApiAnnotations>
	<annotation>com.mycompany.annotations.PublicApi</annotation>
</publicApiAnnotations>
```

## javadocConfiguration

- Type: `section`
- Required: `false`

Configuration linked to the code javadoc reading.

### scanLocations

- Type: `string list`
- Required: `false`

:::warning
Must be configured if one want to have the javadoc read to fill the description value on endpoint / parameters / response / ...
:::

Configure the relative paths (from the projet root) to folders to read. The most common value to configure is "src/main/java".

```xml
<scanLocations>
	<location>src/main/java</location>
	<location>src/main/javagen</location>
	<location>../security-commons/src/main/java</location>
</scanLocations>
```

### encoding

- Type : `string`
- Default value: `UTF-8`

Encoding of the source code.


```xml
<encoding>windows-1252</encoding>
```

## apis

- Type: `section`

Specific configuration for each generated openapi documentation.

:::danger
At least one entry should be configured if you want this plugin to fulfill its purpose.
:::

:::tip
All parameters from the "apiConfiguration" section can be overriden here. Ex:
:::

```xml
<apis>
	<api>
		<locations>
			<location>io.github.kbuntrock.sample.enpoint</location>
		</locations>
		<attachArtifact>true</attachArtifact>
		<defaultProduceConsumeGuessing>true</defaultProduceConsumeGuessing>
	</api>
	<api>
		<tagAnnotations>
			<annotation>RestController</annotation>
		</tagAnnotations>
		<locations>
			<location>io.github.kbuntrock.sample.implementation</location>
		</locations>
		<tag>
			<substitutions>
				<sub>
					<regex>Impl$</regex>
					<substitute></substitute>
				</sub>
			</substitutions>
		</tag>
		<attachArtifact>true</attachArtifact>
		<defaultProduceConsumeGuessing>true</defaultProduceConsumeGuessing>
		<filename>spec-open-api-impl</filename>
	</api>
</apis>
```

### locations

- Type : `string list`

Package names or canonical classes names to document.

:::danger
At least one entry should be configured if you want this plugin to fulfill its purpose.
:::

```xml
<locations>
	<location>io.github.myproject.webservices</location>
	<location>io.github.otherlibrary.webservices</location>
	<location>io.github.myproject.supervision.Autotest</location>
</locations>
```

### filename

- Type : `string`
- Default value: `spec-open-api.yml`

File name of the generated documentation, with its extension.

```xml
<filename>my_file.yaml</filename>
```

### mergeFreeFields

- Type : `boolean`
- Default value : `false`

True to activate "free fields" merging between the common and the specific api configuration. Allow to keep commons values and to override / add other values.

```xml
<mergeFreeFields>true</mergeFreeFields>
```

## analytics

- Type: `boolean`
- Default value: `true`

To ensure this project can be effectively maintained over time, it collects a limited set of anonymous data.
Set to `false` to disable data collection.

Collected data are:
- Java version used to run Maven
- Maven version
- Version of this plugin
- Configured library (Spring, Jakarta REST, or JAX-RS)
- Half SHA-256 hash of the project identifier (groupId + artifactId)

```xml
<configuration>
	<analytics>false</analytics>
</configuration>
```

:::info
Detailed implementation can be found in this [class](https://github.com/kbuntrock/openapi-maven-plugin/blob/dev/openapi-maven-plugin/src/main/java/io/github/kbuntrock/Analytics.java).
:::