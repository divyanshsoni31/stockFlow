package com.stockflow.controller;

import com.stockflow.dto.PurchaseOrderRequest;
import com.stockflow.dto.PurchaseOrderResponse;
import com.stockflow.enums.PurchaseOrderStatus;
import com.stockflow.service.PurchaseOrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/purchase-orders")
@RequiredArgsConstructor
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PurchaseOrderResponse create(@Valid @RequestBody PurchaseOrderRequest request){
        return purchaseOrderService.create(request);
    }

    @GetMapping
    public PagedModel<PurchaseOrderResponse> getAll(@RequestParam(required = false)PurchaseOrderStatus status,
                                                    @PageableDefault(size = 20)Pageable pageable){
        return new PagedModel<>(purchaseOrderService.getAll(status,pageable));
    }

    @GetMapping("/{id}")
    public PurchaseOrderResponse getById(@PathVariable UUID id){
        return purchaseOrderService.getById(id);
    }

    @PostMapping("/{id}/order")
    public PurchaseOrderResponse order(@PathVariable UUID id){
        return purchaseOrderService.order(id);
    }

    @PostMapping("/{id}/receive")
    public PurchaseOrderResponse receive(@PathVariable UUID id){
        return purchaseOrderService.receive(id);
    }

    @PostMapping("/{id}/cancel")
    public PurchaseOrderResponse cancel(@PathVariable UUID id){
        return purchaseOrderService.cancel(id);
    }

}
