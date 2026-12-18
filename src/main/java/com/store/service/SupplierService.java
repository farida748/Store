package com.store.service;

import com.store.exception.DuplicateNameException;
import com.store.exception.HasProductsException;
import com.store.exception.SupplierNotFoundException;
import com.store.model.Supplier;
import com.store.repository.ProductRepository;
import com.store.repository.SupplierRepository;
import com.store.web.dto.CreateSupplierRequest;
import com.store.web.dto.SupplierDto;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class SupplierService {

    private final SupplierRepository repository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository repository, ProductRepository productRepository) {
        this.repository = repository;
        this.productRepository = productRepository;
    }

    public List<SupplierDto> findAll() {
        List<SupplierDto> result = new ArrayList<>();
        for (Supplier supplier : repository.findAll(Sort.by("id"))) {
            result.add(toDto(supplier));
        }
        return result;
    }

    public SupplierDto findById(Long id) {
        return toDto(getSupplier(id));
    }

    public SupplierDto create(CreateSupplierRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("supplier", request.name());
        }
        Supplier supplier = new Supplier(request.name(), request.phone(), request.city());
        return toDto(repository.save(supplier));
    }

    public SupplierDto update(Long id, CreateSupplierRequest request) {
        Supplier supplier = getSupplier(id);
        if (!supplier.getName().equalsIgnoreCase(request.name()) && repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("supplier", request.name());
        }
        supplier.setName(request.name());
        supplier.setPhone(request.phone());
        supplier.setCity(request.city());
        return toDto(repository.save(supplier));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new SupplierNotFoundException(id);
        }
        if (productRepository.existsBySupplierId(id)) {
            throw new HasProductsException("supplier", id);
        }
        repository.deleteById(id);
    }

    private Supplier getSupplier(Long id) {
        Optional<Supplier> supplier = repository.findById(id);
        if (supplier.isEmpty()) {
            throw new SupplierNotFoundException(id);
        }
        return supplier.get();
    }

    private SupplierDto toDto(Supplier supplier) {
        return new SupplierDto(supplier.getId(), supplier.getName(), supplier.getPhone(), supplier.getCity());
    }
}
