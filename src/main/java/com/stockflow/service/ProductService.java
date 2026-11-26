package com.stockflow.service;

import com.stockflow.dto.ProductRequest;
import com.stockflow.dto.ProductResponse;
import com.stockflow.entity.Product;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.DuplicateResourceException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;
    private static final Set<String> SORTABLE_FIELDS = Set.of("name","sku","unitPrice","reorderLevel","createdAt","updatedAt");

    public ProductResponse create(ProductRequest productRequest){
        if(productRepository.existsBySku(productRequest.getSku())){
            throw new DuplicateResourceException("Product SKU already exists: "+productRequest.getSku());
        }
        Product product = modelMapper.map(productRequest,Product.class);

        Product savedProduct = productRepository.saveAndFlush(product);
        log.info("Created product {} ({})",savedProduct.getSku(),savedProduct.getId());
        return toResponse(savedProduct);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(UUID id){
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> search(String search, Boolean active, Pageable pageable){
        for (Sort.Order order : pageable.getSort()) {
            if (!SORTABLE_FIELDS.contains(order.getProperty())) {
                throw new BadRequestException("Cannot sort by: " + order.getProperty());
            }
        }
        String term = (search == null) ? "" : search.trim();
        return productRepository.search(term, active, pageable).map(this::toResponse);
    }

    public ProductResponse update(UUID id,ProductRequest productRequest){
        Product product = findOrThrow(id);
        if(!product.getSku().equals(productRequest.getSku())
                && productRepository.existsBySku(productRequest.getSku())){
            throw new DuplicateResourceException("Product SKU alreaddy exists:" + productRequest.getSku());
        }
        modelMapper.map(productRequest,product);

        Product saved = productRepository.saveAndFlush(product);
        log.info("Product Updated on id: {}",saved.getId());
        return toResponse(saved);
    }

    public ProductResponse setActive(UUID id, boolean active) {
        Product product = findOrThrow(id);
        product.setActive(active);
        Product saved = productRepository.saveAndFlush(product);
        log.info("Product {} active={}", saved.getId(), active);
        return toResponse(saved);
    }

    public Product findOrThrow(UUID id){
        return productRepository.findById(id).orElseThrow(()->new ResourceNotFoundException("Product not found: "+id));
    }

    public ProductResponse toResponse(Product product){
        return modelMapper.map(product,ProductResponse.class);
    }

}
