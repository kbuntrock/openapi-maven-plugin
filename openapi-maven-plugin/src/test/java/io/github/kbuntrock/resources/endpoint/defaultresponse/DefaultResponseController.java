package io.github.kbuntrock.resources.endpoint.defaultresponse;

import io.github.kbuntrock.resources.endpoint.swagger.ErrorEntity;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/default-response")
public class DefaultResponseController {

	// The OpenAPI "default" response is a key of its own: it must be documented next to the 200,
	// never merged into it.
	@ApiResponse(responseCode = "200", description = "The generated id")
	@ApiResponse(responseCode = "default", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
	@GetMapping("/with-success")
	public UUID withSuccess() {
		return UUID.randomUUID();
	}

	// Only a "default" response is declared: the 200 generated from the method signature is kept.
	@ApiResponse(responseCode = "default", description = "Unexpected error", content = @Content(schema = @Schema(implementation = ErrorEntity.class)))
	@GetMapping("/only-default")
	public UUID onlyDefault() {
		return UUID.randomUUID();
	}

	// An @ApiResponse without responseCode is a "default" response too, as in swagger-annotations.
	@ApiResponse(description = "Any other outcome")
	@GetMapping("/without-code")
	public UUID withoutCode() {
		return UUID.randomUUID();
	}
}
