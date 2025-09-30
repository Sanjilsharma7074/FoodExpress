package com.dto;

import lombok.Data;

@Data
public class PaymentDto {
    private Long orderId;
    private String userEmail;
    private double amount;
    private String status;
	public PaymentDto() {
		super();
		// TODO Auto-generated constructor stub
	}
	public PaymentDto(Long orderId, String userEmail, double amount, String status) {
		super();
		this.orderId = orderId;
		this.userEmail = userEmail;
		this.amount = amount;
		this.status = status;
	}
	public Long getOrderId() {
		return orderId;
	}
	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}
	public String getUserEmail() {
		return userEmail;
	}
	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}
	public double getAmount() {
		return amount;
	}
	public void setAmount(double amount) {
		this.amount = amount;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
}