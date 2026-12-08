package com.stockflow.service;

import com.stockflow.dto.WarehouseRequest;
import com.stockflow.dto.WarehouseResponse;
import com.stockflow.entity.Warehouse;
import com.stockflow.exception.DuplicateResourceException;
import com.stockflow.exception.ResourceNotFoundException;
import com.stockflow.repository.WarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class WarehouseService {

    private final WarehouseRepository warehouseRepository;
    private final ModelMapper modelMapper;

    public WarehouseResponse create(WarehouseRequest request){
        if(warehouseRepository.existsByCode(request.getCode())){
            throw new DuplicateResourceException("Warehouse code already exists: "+ request.getCode());
        }
        Warehouse warehouse = modelMapper.map(request, Warehouse.class);

        Warehouse saved = warehouseRepository.saveAndFlush(warehouse);
        log.info("Created warehouse {} ({})",saved.getCode(),saved.getId());
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public WarehouseResponse getById(UUID id){
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<WarehouseResponse> getAll(){
        return warehouseRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    public WarehouseResponse update(UUID id,WarehouseRequest request){
        Warehouse warehouse = findOrThrow(id);
        if(!warehouse.getCode().equals(request.getCode()) && warehouseRepository.existsByCode(request.getCode())){
            throw new DuplicateResourceException("warehouse code already exists: "+ request.getCode());
        }
        modelMapper.map(request, warehouse);

        Warehouse saved = warehouseRepository.saveAndFlush(warehouse);
        log.info("Updated warehouse {}", saved.getId());
        return toResponse(saved);
    }

    public WarehouseResponse setActive(UUID id, boolean active){
        Warehouse warehouse = findOrThrow(id);
        warehouse.setActive(active);
        Warehouse saved = warehouseRepository.saveAndFlush(warehouse);
        log.info("Warehouse {} active={}", saved.getId(), active);
        return toResponse(saved);
    }

    private Warehouse findOrThrow(UUID id){
        return warehouseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Warehouse not found: "+id));
    }

    private WarehouseResponse toResponse(Warehouse warehouse){
        return modelMapper.map(warehouse, WarehouseResponse.class);
    }

}
