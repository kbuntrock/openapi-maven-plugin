package io.github.kbuntrock.model.annotation;

import io.github.kbuntrock.model.DataObject;
import io.github.kbuntrock.yaml.model.Response;

public class OperationResponse {

	/**
	 * HTTP status code, or {@code null} for the OpenAPI {@code default} response (see {@link #isDefaultResponse()}).
	 */
	private Integer code;
	private boolean defaultResponse;
	private String description;
	private DataObject dataObject;
	private String mediaType;

	public OperationResponse() {
	}

	public Integer getCode() {
		return code;
	}

	public void setCode(Integer code) {
		this.code = code;
	}

	/**
	 * @return true for the OpenAPI {@code default} response, which documents every status code not declared explicitly.
	 *         It is a key of its own, distinct from {@code 200}.
	 */
	public boolean isDefaultResponse() {
		return defaultResponse;
	}

	public void setDefaultResponse(boolean defaultResponse) {
		this.defaultResponse = defaultResponse;
	}

	/**
	 * @return the key of this response in the OpenAPI responses map: {@code "default"} or the status code
	 */
	public String getKey() {
		return defaultResponse ? Response.DEFAULT_CODE : String.valueOf(code);
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public DataObject getDataObject() {
		return dataObject;
	}

	public void setDataObject(DataObject dataObject) {
		this.dataObject = dataObject;
	}

	/**
	 * @return the media type explicitly declared through {@code @Content(mediaType = ...)}, or {@code null} if none was
	 *         declared
	 */
	public String getMediaType() {
		return mediaType;
	}

	public void setMediaType(String mediaType) {
		this.mediaType = mediaType;
	}
}
