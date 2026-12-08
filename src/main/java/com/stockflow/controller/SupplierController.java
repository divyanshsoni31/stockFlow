package com.stockflow.controller;

import com.stockflow.dto.SupplierRequest;
import com.stockflow.dto.SupplierResponse;
import com.stockflow.service.SupplierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/suppliers")
@RequiredArgsConstructor
public class SupplierController {

    private final SupplierService supplierService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SupplierResponse create(@Valid @RequestBody SupplierRequest request){
        return supplierService.create(request);
    }

    @GetMapping
    public PagedModel<SupplierResponse> getAll(@PageableDefault(size = 20) Pageable pageable){
        return new PagedModel<>(supplierService.getAll(pageable));
    }

    @GetMapping("/{id}")
    public SupplierResponse getById(@PathVariable UUID id){
        return supplierService.getById(id);
    }

    @PutMapping("/{id}")
    public SupplierResponse update(@PathVariable UUID id,@Valid @RequestBody SupplierRequest request){
        return supplierService.update(id,request);
    }

    @PatchMapping("/{id}/activate")
    public SupplierResponse activate(@PathVariable UUID id){
        return supplierService.setActive(id,true);
    }

    @PatchMapping("/{id}/deactivate")
    public SupplierResponse deactivate(@PathVariable UUID id){
        return supplierService.setActive(id,false);
    }
}
