package com.ecommerce.service;

import java.util.List;

import com.ecommerce.dto.CategoryRequest;
import com.ecommerce.dto.CategoryResponse;

public interface CategoryService {

    CategoryResponse addCategory(CategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    CategoryResponse updateCategory(Long id,
                                    CategoryRequest request);

    void deleteCategory(Long id);

}