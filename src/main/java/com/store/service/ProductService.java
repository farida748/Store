package com.store.service;

import com.store.exception.CategoryNotFoundException;
import com.store.exception.DuplicateNameException;
import com.store.exception.NotEnoughStockException;
import com.store.exception.PriceChangeTooBigException;
import com.store.exception.ProductNotFoundException;
import com.store.exception.StockLimitException;
import com.store.exception.SupplierNotFoundException;
import com.store.model.Category;
import com.store.model.Product;
import com.store.model.Supplier;
import com.store.repository.CategoryRepository;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.CreateProductRequest;
import com.store.web.dto.ProductDto;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository repository, CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<ProductDto> findAll() {
        return toDtos(repository.findAll(Sort.by("id")));
    }

    public List<ProductDto> findByCategory(Long categoryId) {
        getCategory(categoryId);
        return toDtos(repository.findByCategoryIdOrderById(categoryId));
    }

    public List<ProductDto> findBySupplier(Long supplierId) {
        getSupplier(supplierId);
        return toDtos(repository.findBySupplierIdOrderById(supplierId));
    }

    public ProductDto findById(Long id) {
        return toDto(getProduct(id));
    }

    public ProductDto create(CreateProductRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("product", request.name());
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(request.name(), request.price(), request.stock(), category, supplier);
        return toDto(repository.save(product));
    }

    public ProductDto update(Long id, CreateProductRequest request) {
        Product product = getProduct(id);
        if (!product.getName().equalsIgnoreCase(request.name()) && repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("product", request.name());
        }
        checkPriceChange(product.getPrice(), request.price());
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toDto(repository.save(product));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        repository.deleteById(id);
    }

    public ProductDto sell(Long id, int quantity) {
        Product product = getProduct(id);
        if (quantity > product.getStock()) {
            throw new NotEnoughStockException(quantity, product.getStock());
        }
        product.setStock(product.getStock() - quantity);
        return toDto(repository.save(product));
    }

    public ProductDto restock(Long id, int quantity) {
        Product product = getProduct(id);
        if (product.getStock() > Integer.MAX_VALUE - quantity) {
            throw new StockLimitException();
        }
        product.setStock(product.getStock() + quantity);
        return toDto(repository.save(product));
    }

    // exactly half is allowed, more than half is not.
    // difference * 2 > oldPrice is the same as difference > oldPrice / 2, but without losing the fraction
    private void checkPriceChange(int oldPrice, int newPrice) {
        long difference = Math.abs((long) newPrice - oldPrice);
        if (difference * 2 > oldPrice) {
            throw new PriceChangeTooBigException(oldPrice, newPrice);
        }
    }

    private Product getProduct(Long id) {
        Optional<Product> product = repository.findById(id);
        if (product.isEmpty()) {
            throw new ProductNotFoundException(id);
        }
        return product.get();
    }

    private Category getCategory(Long id) {
        Optional<Category> category = categoryRepository.findById(id);
        if (category.isEmpty()) {
            throw new CategoryNotFoundException(id);
        }
        return category.get();
    }

    private Supplier getSupplier(Long id) {
        Optional<Supplier> supplier = supplierRepository.findById(id);
        if (supplier.isEmpty()) {
            throw new SupplierNotFoundException(id);
        }
        return supplier.get();
    }

    private List<ProductDto> toDtos(List<Product> products) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : products) {
            result.add(toDto(product));
        }
        return result;
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getPrice(), product.getStock(),
                product.getCategory().getId(), product.getCategory().getName(),
                product.getSupplier().getId(), product.getSupplier().getName());
    }
}
