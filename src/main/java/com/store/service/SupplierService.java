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

@Service
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    public List<SupplierDto> findAll() {
        List<SupplierDto> dtos = new ArrayList<>();
        for (Supplier supplier : supplierRepository.findAll(Sort.by("id"))) {
            dtos.add(toDto(supplier));
        }
        return dtos;
    }

    public SupplierDto findById(Long id) {
        return toDto(getSupplier(id));
    }

    public SupplierDto create(CreateSupplierRequest request) {
        checkNameIsFree(request.name());
        Supplier supplier = new Supplier(request.name(), request.phone(), request.city());
        return toDto(supplierRepository.save(supplier));
    }

    public SupplierDto update(Long id, CreateSupplierRequest request) {
        Supplier supplier = getSupplier(id);
        // saving it with its own name is fine
        if (!supplier.getName().equalsIgnoreCase(request.name())) {
            checkNameIsFree(request.name());
        }
        supplier.setName(request.name());
        supplier.setPhone(request.phone());
        supplier.setCity(request.city());
        return toDto(supplierRepository.save(supplier));
    }

    public void delete(Long id) {
        Supplier supplier = getSupplier(id);
        if (productRepository.existsBySupplierId(id)) {
            throw new HasProductsException("supplier", id);
        }
        supplierRepository.delete(supplier);
    }

    private void checkNameIsFree(String name) {
        if (supplierRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateNameException("supplier", name);
        }
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private SupplierDto toDto(Supplier supplier) {
        return new SupplierDto(supplier.getId(), supplier.getName(), supplier.getPhone(), supplier.getCity());
    }
}
