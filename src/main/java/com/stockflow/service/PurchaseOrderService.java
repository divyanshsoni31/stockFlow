package com.stockflow.service;

import com.stockflow.dto.PurchaseOrderLineRequest;
import com.stockflow.dto.PurchaseOrderRequest;
import com.stockflow.dto.PurchaseOrderResponse;
import com.stockflow.entity.PurchaseOrder;
import com.stockflow.entity.PurchaseOrderLine;
import com.stockflow.entity.Supplier;
import com.stockflow.entity.Warehouse;
import com.stockflow.enums.MovementType;
import com.stockflow.enums.PurchaseOrderStatus;
import com.stockflow.exception.BadRequestException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.PurchaseOrderRepository;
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

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class PurchaseOrderService {

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final InventoryService inventoryService;
    private final ModelMapper modelMapper;

    public PurchaseOrderResponse create(PurchaseOrderRequest request){
        Supplier supplier = supplierRepository.findById(request.getSupplierId())
                .orElseThrow(()-> new ResourceNotFoundException("Supplier not found: "+request.getSupplierId()));
        if(!supplier.isActive()){
            throw new BadRequestException("Supplier is inactive: "+ supplier.getCode());
        }
        Warehouse warehouse = inventoryService.findActiveWarehouse(request.getWarehouseId());

        PurchaseOrder po = new PurchaseOrder();
        po.setSupplier(supplier);
        po.setWarehouse(warehouse);
        po.setExpectedDate(request.getExpectedDate());
        po.setNotes(request.getNotes());

        Set<UUID> seen = new HashSet<>();
        for(PurchaseOrderLineRequest lineRequest: request.getLines()){
            if(!seen.add(lineRequest.getProductId())){
                throw new BadRequestException("Product appears twice in lines: "+ lineRequest.getProductId());
            }
            PurchaseOrderLine line = new PurchaseOrderLine();
            line.setProduct(inventoryService.findActiveProduct(lineRequest.getProductId()));
            line.setQuantity(lineRequest.getQuantity());
            line.setUnitCost(lineRequest.getUnitCost());
            po.addLine(line);
        }

        PurchaseOrder saved = purchaseOrderRepository.saveAndFlush(po);
        log.info("Created purchase order {} for supplier {}",saved.getPoNumber(),supplier.getCode());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public PurchaseOrderResponse getById(UUID id){
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public Page<PurchaseOrderResponse> getAll(PurchaseOrderStatus status, Pageable pageable){
        Pageable sorted = PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                Sort.by("createdAt").descending());
        Page<PurchaseOrder> page = (status == null )
                ?purchaseOrderRepository.findAll(sorted)
                : purchaseOrderRepository.findByStatus(status,sorted);
        return page.map(this::toResponse);
    }

    public PurchaseOrderResponse order(UUID id){
        PurchaseOrder po = findOrThrow(id);
        requireStatus(po,PurchaseOrderStatus.DRAFT,"order");
        po.setStatus(PurchaseOrderStatus.ORDERED);
        po.setOrderedAt(Instant.now());
        log.info("Purchase order {} ordered",po.getPoNumber());
        return toResponse(purchaseOrderRepository.saveAndFlush(po));
    }

    public PurchaseOrderResponse receive(UUID id){
        PurchaseOrder po = findOrThrow(id);
        requireStatus(po,PurchaseOrderStatus.ORDERED,"receive");
        if(!po.getWarehouse().isActive()){
            throw new BadRequestException("Warehouse is inactive: "+po.getWarehouse().getCode());
        }

        for (PurchaseOrderLine line: po.getLines()){
            inventoryService.applyMovement(po.getWarehouse(),line.getProduct(), MovementType.PURCHASE,
                    line.getQuantity(),"Received "+po.getPoNumber(),"PURCHASE_ORDER",po.getId());
        }
        po.setStatus(PurchaseOrderStatus.RECEIVED);
        po.setReceivedAt(Instant.now());
        log.info("Purchase order {} received into {} ",po.getPoNumber(),po.getWarehouse().getCode());
        return toResponse(purchaseOrderRepository.saveAndFlush(po));
    }

    public PurchaseOrderResponse cancel(UUID id){
        PurchaseOrder po = findOrThrow(id);
        if (po.getStatus() != PurchaseOrderStatus.DRAFT && po.getStatus() != PurchaseOrderStatus.ORDERED){
            throw new BadRequestException("Only DRAFT or ORDERED purchase orders can be cancelled. "+po.getPoNumber()
            +" is "+po.getStatus());
        }
        po.setStatus(PurchaseOrderStatus.CANCELLED);
        log.info("Purchase order {} cancelled",po.getPoNumber());
        return toResponse(purchaseOrderRepository.saveAndFlush(po));
    }

    private PurchaseOrder findOrThrow(UUID id){
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Purchase order not found: "+ id));
    }

    private PurchaseOrderResponse toResponse(PurchaseOrder po){
        return modelMapper.map(po,PurchaseOrderResponse.class);
    }

    private void requireStatus(PurchaseOrder po,PurchaseOrderStatus expected,String action){
        if(po.getStatus() != expected){
            throw new BadRequestException("Cannot "+action+" "+po.getPoNumber()+": status is "
                    +po.getStatus()+", must be "+expected);
        }
    }
}
