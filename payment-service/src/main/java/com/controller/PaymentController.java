package com.controller;

import com.dto.PaymentDto;
import com.entity.Payment;
import com.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> makePayment(@RequestBody PaymentDto dto) {
        return ResponseEntity.ok(paymentService.makePayment(dto));
    }

    @GetMapping("/user/{email}")
    public ResponseEntity<List<Payment>> getUserPayments(@PathVariable String email) {
        return ResponseEntity.ok(paymentService.getUserPayments(email));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Payment> updatePaymentStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(paymentService.updatePaymentStatus(id, status));
    }
}
