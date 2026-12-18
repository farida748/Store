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
import java.util.Optional;

@Service
public class CategoryService {

    private final CategoryRepository repository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<CategoryDto> findAll() {
        List<CategoryDto> result = new ArrayList<>();
        for (Category category : repository.findAll(Sort.by("id"))) {
            result.add(toDto(category));
        }
        return result;
    }

    public CategoryDto findById(Long id) {
        return toDto(getCategory(id));
    }

    public CategoryDto create(CreateCategoryRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("category", request.name());
        }
        Category category = new Category(request.name());
        return toDto(repository.save(category));
    }

    public CategoryDto update(Long id, CreateCategoryRequest request) {
        Category category = getCategory(id);
        if (!category.getName().equalsIgnoreCase(request.name()) && repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("category", request.name());
        }
        category.setName(request.name());
        return toDto(repository.save(category));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new HasProductsException("category", id);
        }
        repository.deleteById(id);
    }

    private Category getCategory(Long id) {
        Optional<Category> category = repository.findById(id);
        if (category.isEmpty()) {
            throw new CategoryNotFoundException(id);
        }
        return category.get();
    }

    // productCount and stockValue are calculated, they are not columns in the table
    private CategoryDto toDto(Category category) {
        List<Product> products = productRepository.findByCategoryIdOrderById(category.getId());
        long stockValue = 0;
        for (Product product : products) {
            stockValue += (long) product.getPrice() * product.getStock();
        }
        return new CategoryDto(category.getId(), category.getName(), products.size(), stockValue);
    }
}
