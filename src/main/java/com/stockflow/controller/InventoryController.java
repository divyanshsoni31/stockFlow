package com.stockflow.controller;

import com.stockflow.dto.*;
import com.stockflow.enums.MovementType;
import com.stockflow.service.InventoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @PostMapping("/movements")
    @ResponseStatus(HttpStatus.CREATED)
    public InventoryResponse recordMovement(@Valid @RequestBody StockMovementRequest request,
                                            @AuthenticationPrincipal Jwt jwt){
        boolean managerOnly = request.getMovementType() == MovementType.ADJUSTMENT || request.getMovementType() == MovementType.OPENING;
        if (managerOnly && "STAFF".equals(jwt.getClaimAsString("role"))){
            throw new AccessDeniedException("STAFF cannot record "+request.getMovementType()+" movements");
        }
        return inventoryService.recordMovement(request);
    }

    @GetMapping
    public InventoryResponse getStock(@RequestParam UUID warehouseId, @RequestParam UUID productId){
        return inventoryService.getStock(warehouseId,productId);
    }

    @GetMapping("/warehouse/{warehouseId}")
    public PagedModel<InventoryResponse> getByWarehouse(@PathVariable UUID warehouseId,
                                                        @PageableDefault(size = 20) Pageable pageable){
        return new PagedModel<>(inventoryService.getByWarehouse(warehouseId,pageable));
    }

    @GetMapping("/product/{productId}")
    public List<InventoryResponse> getByProduct(@PathVariable UUID productId){
        return inventoryService.getByProduct(productId);
    }

    @GetMapping("/low-stock")
    public List<InventoryResponse> getLowStock(){
        return inventoryService.getLowStock();
    }

    @GetMapping("/movements")
    public PagedModel<StockMovementResponse> getHistory(@RequestParam UUID warehouseId,
                                                        @RequestParam UUID productId,
                                                        @PageableDefault(size = 20) Pageable pageable){
        return new PagedModel<>(inventoryService.getHistory(warehouseId,productId,pageable));
    }

    @PostMapping("/transfers")
    @ResponseStatus(HttpStatus.CREATED)
    public TransferResponse transfer(@Valid @RequestBody TransferRequest request){
        return inventoryService.transfer(request);
    }

}
