package com.lumo.delumo.service;

import com.lumo.delumo.dto.CategoryDtos.*;
import com.lumo.delumo.entity.Category;
import com.lumo.delumo.repository.CategoryRepository;
import com.lumo.delumo.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    private UUID currentUserId() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"))
                .getId();
    }

    public CategoryResponse create(CreateCategoryRequest request) {
        Category category = Category.builder()
                .userId(currentUserId())
                .name(request.name())
                .icon(request.icon())
                .color(request.color())
                .build();

        categoryRepository.save(category);
        return CategoryResponse.from(category);
    }

    public List<CategoryResponse> list() {
        return categoryRepository.findByUserId(currentUserId())
                .stream().map(CategoryResponse::from).collect(Collectors.toList());
    }

    public void delete(UUID categoryId) {
        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new IllegalArgumentException("Категория не найдена"));

        if (!category.getUserId().equals(currentUserId())) {
            throw new IllegalArgumentException("Нет доступа");
        }

        categoryRepository.delete(category);
    }
}