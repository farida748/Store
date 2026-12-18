package com.store.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateProductRequest(

        @NotBlank(message = "name is required")
        @Size(max = 255, message = "name must be at most 255 characters")
        String name,

        @NotNull(message = "price is required")
        @Min(value = 1, message = "price must be at least 1")
        Integer price,

        @NotNull(message = "stock is required")
        @Min(value = 0, message = "stock must be at least 0")
        Integer stock,

        @NotNull(message = "categoryId is required")
        Long categoryId,

        @NotNull(message = "supplierId is required")
        Long supplierId
) {
}
