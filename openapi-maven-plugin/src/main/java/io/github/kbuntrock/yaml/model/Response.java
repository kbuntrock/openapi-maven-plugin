package io.github.kbuntrock.yaml.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.github.kbuntrock.model.annotation.OperationResponse;
import java.util.LinkedHashMap;
import java.util.Map;

public class Response {

	/**
	 * Key of the OpenAPI response documenting every status code not declared explicitly.
	 */
	public static final String DEFAULT_CODE = "default";

	/**
	 * http code or default
	 */
	@JsonIgnore
	private Object code;
	private String description;

	@JsonInclude(JsonInclude.Include.NON_EMPTY)
	private final Map<String, Content> content = new LinkedHashMap<>();

	public Response() {
	}

	public Map<String, Content> getContent() {
		return content;
	}

	public Object getCode() {
		return code;
	}

	public void setCode(Integer code, String defaultSuccessfulOperationDescription) {
		if(code >= 200 && code < 300) {
			this.description = defaultSuccessfulOperationDescription;
		}
		// OpenAPI 3.0 requires response codes to be strings.
		this.code = String.valueOf(code);
	}

	/**
	 * Same as {@link #setCode(Integer, String)}, but also accepts the {@code default} response, which never receives the
	 * default successful operation description since it is not a success code.
	 */
	public void setCode(OperationResponse operationResponse, String defaultSuccessfulOperationDescription) {
		if(operationResponse.isDefaultResponse()) {
			this.code = DEFAULT_CODE;
		} else {
			setCode(operationResponse.getCode(), defaultSuccessfulOperationDescription);
		}
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}
}
