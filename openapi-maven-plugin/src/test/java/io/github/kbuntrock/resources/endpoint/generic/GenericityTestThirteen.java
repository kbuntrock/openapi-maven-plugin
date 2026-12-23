package io.github.kbuntrock.resources.endpoint.generic;

import io.github.kbuntrock.resources.Constants;
import io.github.kbuntrock.resources.dto.GenericArrayItemDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@RequestMapping(Constants.BASE_API + "/genericity-test-thirteen")
public interface GenericityTestThirteen {

	@GetMapping
	GenericArrayItemDto<String>[] getItems();
}
