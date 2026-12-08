package com.stockflow.service;

import com.stockflow.dto.SupplierRequest;
import com.stockflow.dto.SupplierResponse;
import com.stockflow.entity.Supplier;
import com.stockflow.exception.DuplicateResourceException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.SupplierRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;


@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class SupplierService {

    private final SupplierRepository supplierRepository;
    private final ModelMapper modelMapper;

    public SupplierResponse create(SupplierRequest request){
        if(supplierRepository.existsByCode(request.getCode())){
            throw new DuplicateResourceException("Supplier code already exists: "+ request.getCode());
        }
        Supplier supplier = modelMapper.map(request, Supplier.class);

        Supplier saved = supplierRepository.saveAndFlush(supplier);
        log.info("Created supplier {} ({})",saved.getCode(),saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public SupplierResponse getById(UUID id){
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<SupplierResponse> getAll(Pageable pageable){
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by("name"));
        return supplierRepository.findAll(sorted).map(this::toResponse);
    }

    public SupplierResponse update(UUID id,SupplierRequest request){
        Supplier supplier = findOrThrow(id);
        if(!supplier.getCode().equals(request.getCode()) && supplierRepository.existsByCode(request.getCode())){
            throw new DuplicateResourceException("Supplier code already exists: "+ request.getCode());
        }
        modelMapper.map(request, supplier);

        Supplier saved = supplierRepository.saveAndFlush(supplier);
        log.info("Updated supplier {}", saved.getId());
        return toResponse(saved);
    }

    public SupplierResponse setActive(UUID id, boolean active){
        Supplier supplier = findOrThrow(id);
        supplier.setActive(active);
        Supplier saved = supplierRepository.saveAndFlush(supplier);
        log.info("Supplier {} active={}", saved.getId(), active);
        return toResponse(saved);
    }

    private Supplier findOrThrow(UUID id){
        return supplierRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Supplier not found: "+id));
    }

    private SupplierResponse toResponse(Supplier supplier){
        return modelMapper.map(supplier, SupplierResponse.class);
    }
}
