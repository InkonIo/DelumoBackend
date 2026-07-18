package com.lumo.delumo.dto;

import com.lumo.delumo.entity.Category;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class CategoryDtos {

    public record CreateCategoryRequest(
            @NotBlank String name,
            String icon,
            String color
    ) {}

    public record CategoryResponse(
            UUID id,
            String name,
            String icon,
            String color
    ) {
        public static CategoryResponse from(Category c) {
            return new CategoryResponse(c.getId(), c.getName(), c.getIcon(), c.getColor());
        }
    }
}