package com.stockflow.controller;

import com.stockflow.dto.ProductRequest;
import com.stockflow.dto.ProductResponse;
import com.stockflow.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse createProduct(@Valid @RequestBody ProductRequest productRequest){
        return productService.create(productRequest);
    }

    @GetMapping
    public PagedModel<ProductResponse> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "name")Pageable pageable
            ){
        return new PagedModel<>(productService.search(search,active,pageable));
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable UUID id){
        return productService.getById(id);
    }

    @PutMapping("/{id}")
    public ProductResponse update(@PathVariable UUID id,@Valid @RequestBody ProductRequest productRequest){
        return productService.update(id,productRequest);
    }

    @PatchMapping("/{id}/activate")
    public ProductResponse activateProduct(@PathVariable UUID id){
        return productService.setActive(id,true);
    }

    @PatchMapping("/{id}/deactivate")
    public ProductResponse deactivateProduct(@PathVariable UUID id){
        return productService.setActive(id,false);
    }

}
