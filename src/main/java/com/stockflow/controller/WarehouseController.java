package com.stockflow.controller;

import com.stockflow.dto.WarehouseRequest;
import com.stockflow.dto.WarehouseResponse;
import com.stockflow.service.WarehouseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("${api.prefix}/warehouses")
@RequiredArgsConstructor
public class WarehouseController {

    private final WarehouseService warehouseService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WarehouseResponse create(@Valid @RequestBody WarehouseRequest request){
        return warehouseService.create(request);
    }

    @GetMapping
    public List<WarehouseResponse> getAll(){
        return warehouseService.getAll();
    }

    @GetMapping("/{id}")
    public WarehouseResponse getById(@PathVariable UUID id){
        return warehouseService.getById(id);
    }

    @PutMapping("/{id}")
    public WarehouseResponse update(@PathVariable UUID id,@Valid @RequestBody WarehouseRequest request){
        return warehouseService.update(id, request);
    }

    @PatchMapping("/{id}/activate")
    public WarehouseResponse activate(@PathVariable UUID id) {
        return warehouseService.setActive(id, true);
    }

    @PatchMapping("/{id}/deactivate")
    public WarehouseResponse deactivate(@PathVariable UUID id) {
        return warehouseService.setActive(id, false);
    }
}
