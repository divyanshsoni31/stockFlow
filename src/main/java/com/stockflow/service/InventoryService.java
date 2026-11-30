package com.stockflow.service;

import com.stockflow.dto.*;
import com.stockflow.entity.Inventory;
import com.stockflow.entity.Product;
import com.stockflow.entity.StockMovement;
import com.stockflow.entity.Warehouse;
import com.stockflow.enums.MovementType;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.InventoryRepository;
import com.stockflow.repository.ProductRepository;
import com.stockflow.repository.StockMovementRepository;
import com.stockflow.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final StockMovementRepository stockMovementRepository;
    private final WarehouseRepository warehouseRepository;
    private final ProductRepository productRepository;
    private final ModelMapper modelMapper;

    public InventoryResponse recordMovement(StockMovementRequest stockMovementRequest){
        Warehouse warehouse = findActiveWarehouse(stockMovementRequest.getWarehouseId());
        Product product = findActiveProduct(stockMovementRequest.getProductId());
        validateDelta(stockMovementRequest.getMovementType(), stockMovementRequest.getQuantityDelta());

        Inventory saved = applyMovement(warehouse, product, stockMovementRequest.getMovementType(),
                stockMovementRequest.getQuantityDelta(), stockMovementRequest.getNotes(),null, null);
        return toResponse(saved);
    }

    public TransferResponse transfer(TransferRequest transferRequest){
        if(transferRequest.getFromWarehouseId().equals(transferRequest.getToWarehouseId())){
            throw new BadRequestException("Source and destination warehouse must be diffrent.");
        }

        Warehouse from = findActiveWarehouse(transferRequest.getFromWarehouseId());
        Warehouse to = findActiveWarehouse(transferRequest.getToWarehouseId());
        Product product = findActiveProduct(transferRequest.getProductId());
        int qty = transferRequest.getQuantity();
        UUID transferId = UUID.randomUUID();

        Inventory source = applyMovement(from, product, MovementType.TRANSFER_OUT, -qty, transferRequest.getNotes(), "TRANSFER",transferId);
        Inventory destination = applyMovement(to, product, MovementType.TRANSFER_IN, qty, transferRequest.getNotes(), "TRANSFER",transferId);

        log.info("Transfer {}: {} x{} from {} to {}", transferId, product.getSku(), qty, from.getCode(), to.getCode());
        return new TransferResponse(transferId, toResponse(source), toResponse(destination));
    }

    private Inventory applyMovement(Warehouse warehouse,Product product,MovementType movementType
                            ,int delta,String notes,String referenceType,UUID referenceId){
        Inventory inventory = inventoryRepository.
                findByWarehouseIdAndProductId(warehouse.getId(),product.getId())
                .orElseGet(() -> {
                    Inventory newRow = new Inventory();
                    newRow.setWarehouse(warehouse);
                    newRow.setProduct(product);
                    return newRow;
                });

        int newOnHand = inventory.getQuantityOnHand() + delta;
        if(newOnHand < inventory.getQuantityReserved()){
            throw new BadRequestException("Insufficient stock in "+warehouse.getCode()
                            +". Available: "+inventory.getQuantityAvailable()+", requested: "+Math.abs(delta));
        }
        inventory.setQuantityOnHand(newOnHand);
        Inventory saved = inventoryRepository.saveAndFlush(inventory);

        StockMovement movement = new StockMovement();
        movement.setWarehouse(warehouse);
        movement.setProduct(product);
        movement.setMovementType(movementType);
        movement.setQuantityDelta(delta);
        movement.setNotes(notes);
        movement.setReferenceType(referenceType);
        movement.setReferenceId(referenceId);
        stockMovementRepository.save(movement);

        log.info("{} {} of {} at {} -> on hand {}", movementType, delta, product.getSku(), warehouse.getCode(), newOnHand);
        return saved;
    }


    @Transactional(readOnly = true)
    public InventoryResponse getStock(UUID warehouseId,UUID productId){
        return inventoryRepository.findByWarehouseIdAndProductId(warehouseId,productId)
                .map(this::toResponse)
                .orElseThrow(()-> new ResourceNotFoundException("No stock record for this product in this warehouse"));
    }

    @Transactional(readOnly = true)
    public Page<InventoryResponse> getByWarehouse(UUID warehouseID, Pageable pageable){
        Pageable sorted = PageRequest.of(pageable.getPageNumber(),pageable.getPageSize(),
                Sort.by("product.name"));
        return inventoryRepository.findByWarehouseId(warehouseID, sorted).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getByProduct(UUID productId){
        return inventoryRepository.findByProductId(productId).stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<InventoryResponse> getLowStock(){
        return inventoryRepository.findLowStock().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> getHistory(UUID warehouseId,UUID productId,Pageable pageable){
        Pageable newestFirst = PageRequest.of(pageable.getPageNumber(),pageable.getPageSize(),
                Sort.by(Sort.Direction.DESC,"createdAt"));
        return stockMovementRepository.findByWarehouseIdAndProductId(warehouseId,productId,newestFirst)
                .map(m -> modelMapper.map(m, StockMovementResponse.class));
    }

    public void validateDelta(MovementType movementType,int delta){
        if(delta == 0){
            throw new BadRequestException("Quantity cannot be 0");
        }
        switch (movementType){
            case OPENING, PURCHASE, RETURN -> {
                if (delta < 0) throw new BadRequestException(movementType + " must add stock (positive quantity)");
            }
            case SALE -> {
                if (delta > 0) throw new BadRequestException("Sale must remove stock (negative quantity)");
            }
            case ADJUSTMENT -> { /* can be + or - */}
            case TRANSFER_IN, TRANSFER_OUT ->
                throw new BadRequestException("Use the transfer endpoint for transfers");
        }
    }

    public InventoryResponse toResponse(Inventory inventory){
        return modelMapper.map(inventory, InventoryResponse.class);
    }

    public Warehouse findActiveWarehouse(UUID warehouseId){
        Warehouse warehouse = warehouseRepository.findById(warehouseId)
                .orElseThrow(()-> new ResourceNotFoundException("Warehouse not found: "+warehouseId));
        if(!warehouse.isActive()){
            throw new BadRequestException("Warehouse is inactive: "+warehouse.getCode());
        }
        return warehouse;
    }

    public Product findActiveProduct(UUID productId){
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: "+productId));

        if(!product.isActive()){
            throw new BadRequestException("Product is inactive: "+ product.getSku());
        }
        return product;
    }
}
