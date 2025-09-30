package com.service;

import com.dto.DeliveryDto;
import com.entity.Delivery;
import com.repository.DeliveryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public DeliveryService(DeliveryRepository deliveryRepository) {
        this.deliveryRepository = deliveryRepository;
    }

    public Delivery assignDelivery(DeliveryDto dto) {
        Delivery delivery = new Delivery();
        delivery.setOrderId(dto.getOrderId());
        delivery.setDeliveryPerson(dto.getDeliveryPerson());
        delivery.setStatus(dto.getStatus());
        return deliveryRepository.save(delivery);
    }

    public List<Delivery> getDeliveriesByPerson(String deliveryPerson) {
        return deliveryRepository.findByDeliveryPerson(deliveryPerson);
    }

    public Delivery updateStatus(Long deliveryId, String status) {
        Delivery delivery = deliveryRepository.findById(deliveryId)
                .orElseThrow(() -> new RuntimeException("Delivery not found"));
        delivery.setStatus(status);
        if ("DELIVERED".equals(status)) {
            delivery.setDeliveredAt(new java.util.Date());
        }
//        return deliveryRepository.save(delivery);
        return deliveryRepository.save(delivery);
}
}
