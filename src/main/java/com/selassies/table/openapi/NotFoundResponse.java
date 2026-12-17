package com.selassies.table.openapi;

import com.selassies.table.web.GlobalExceptionHandler.ApiError;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@ApiResponse(responseCode = "404", description = "The table or reservation does not exist",
        content = @Content(mediaType = "application/json",
                schema = @Schema(implementation = ApiError.class)))
public @interface NotFoundResponse {
}
