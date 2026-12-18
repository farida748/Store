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

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    public List<ProductDto> findAll() {
        return toDtos(productRepository.findAll(Sort.by("id")));
    }

    public List<ProductDto> findByCategory(Long categoryId) {
        getCategory(categoryId); // 404 if it does not exist
        return toDtos(productRepository.findByCategoryIdOrderById(categoryId));
    }

    public List<ProductDto> findBySupplier(Long supplierId) {
        getSupplier(supplierId); // 404 if it does not exist
        return toDtos(productRepository.findBySupplierIdOrderById(supplierId));
    }

    public ProductDto findById(Long id) {
        return toDto(getProduct(id));
    }

    public ProductDto create(CreateProductRequest request) {
        checkNameIsFree(request.name());
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(request.name(), request.price(), request.stock(), category, supplier);
        return toDto(productRepository.save(product));
    }

    public ProductDto update(Long id, CreateProductRequest request) {
        Product product = getProduct(id);
        // saving it with its own name is fine
        if (!product.getName().equalsIgnoreCase(request.name())) {
            checkNameIsFree(request.name());
        }
        checkPriceChange(product.getPrice(), request.price());
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toDto(productRepository.save(product));
    }

    public void delete(Long id) {
        productRepository.delete(getProduct(id));
    }

    public ProductDto sell(Long id, int quantity) {
        Product product = getProduct(id);
        if (quantity > product.getStock()) {
            throw new NotEnoughStockException(quantity, product.getStock());
        }
        product.setStock(product.getStock() - quantity);
        return toDto(productRepository.save(product));
    }

    public ProductDto restock(Long id, int quantity) {
        Product product = getProduct(id);
        if (product.getStock() > Integer.MAX_VALUE - quantity) {
            throw new StockLimitException();
        }
        product.setStock(product.getStock() + quantity);
        return toDto(productRepository.save(product));
    }

    // changing it by exactly half is still ok
    private void checkPriceChange(int oldPrice, int newPrice) {
        if (Math.abs((double) newPrice - oldPrice) > oldPrice / 2.0) {
            throw new PriceChangeTooBigException(oldPrice, newPrice);
        }
    }

    private void checkNameIsFree(String name) {
        if (productRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("product", name);
        }
    }

    private Product getProduct(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private List<ProductDto> toDtos(List<Product> products) {
        List<ProductDto> dtos = new ArrayList<>();
        for (Product product : products) {
            dtos.add(toDto(product));
        }
        return dtos;
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(product.getId(), product.getName(), product.getPrice(), product.getStock(),
                product.getCategory().getId(), product.getCategory().getName(),
                product.getSupplier().getId(), product.getSupplier().getName());
    }
}
