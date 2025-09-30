package com.dto;

import lombok.Data;

@Data
public class DeliveryDto {
    private Long orderId;
    private String deliveryPerson;
    private String status;
	public DeliveryDto() {
		super();
		// TODO Auto-generated constructor stub
	}
	public DeliveryDto(Long orderId, String deliveryPerson, String status) {
		super();
		this.orderId = orderId;
		this.deliveryPerson = deliveryPerson;
		this.status = status;
	}
	public Long getOrderId() {
		return orderId;
	}
	public void setOrderId(Long orderId) {
		this.orderId = orderId;
	}
	public String getDeliveryPerson() {
		return deliveryPerson;
	}
	public void setDeliveryPerson(String deliveryPerson) {
		this.deliveryPerson = deliveryPerson;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
}