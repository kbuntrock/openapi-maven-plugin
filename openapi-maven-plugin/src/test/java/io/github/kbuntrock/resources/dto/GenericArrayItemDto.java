package io.github.kbuntrock.resources.dto;

public class GenericArrayItemDto<T> {

	private T content;

	private NestedDto nested;

	public T getContent() {
		return content;
	}

	public void setContent(T content) {
		this.content = content;
	}

	public NestedDto getNested() {
		return nested;
	}

	public void setNested(NestedDto nested) {
		this.nested = nested;
	}
}
