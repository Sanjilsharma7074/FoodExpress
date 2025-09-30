package com.controller;

import com.dto.DeliveryDto;
import com.entity.Delivery;
import com.service.DeliveryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/deliveries")
public class DeliveryController {

    private final DeliveryService deliveryService;

    public DeliveryController(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @PostMapping
    public ResponseEntity<Delivery> assignDelivery(@RequestBody DeliveryDto dto) {
        return ResponseEntity.ok(deliveryService.assignDelivery(dto));
    }

    @GetMapping("/person/{deliveryPerson}")
    public ResponseEntity<List<Delivery>> getDeliveries(@PathVariable String deliveryPerson) {
        return ResponseEntity.ok(deliveryService.getDeliveriesByPerson(deliveryPerson));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Delivery> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(deliveryService.updateStatus(id, status));
    }
}
