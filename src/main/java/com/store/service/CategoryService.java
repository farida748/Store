package com.store.service;

import com.store.exception.CategoryNotFoundException;
import com.store.exception.DuplicateNameException;
import com.store.exception.HasProductsException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.web.dto.CategoryDto;
import com.store.web.dto.CreateCategoryRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<CategoryDto> findAll() {
        List<CategoryDto> dtos = new ArrayList<>();
        for (Category category : categoryRepository.findAll(Sort.by("id"))) {
            dtos.add(toDto(category));
        }
        return dtos;
    }

    public CategoryDto findById(Long id) {
        return toDto(getCategory(id));
    }

    public CategoryDto create(CreateCategoryRequest request) {
        checkNameIsFree(request.name());
        Category category = new Category(request.name());
        return toDto(categoryRepository.save(category));
    }

    public CategoryDto update(Long id, CreateCategoryRequest request) {
        Category category = getCategory(id);
        // saving it with its own name is fine
        if (!category.getName().equalsIgnoreCase(request.name())) {
            checkNameIsFree(request.name());
        }
        category.setName(request.name());
        return toDto(categoryRepository.save(category));
    }

    public void delete(Long id) {
        Category category = getCategory(id);
        if (productRepository.existsByCategoryId(id)) {
            throw new HasProductsException("category", id);
        }
        categoryRepository.delete(category);
    }

    private void checkNameIsFree(String name) {
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("category", name);
        }
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private CategoryDto toDto(Category category) {
        List<Product> products = productRepository.findByCategoryIdOrderById(category.getId());
        long stockValue = 0;
        for (Product product : products) {
            stockValue += (long) product.getPrice() * product.getStock();
        }
        return new CategoryDto(category.getId(), category.getName(), products.size(), stockValue);
    }
}
