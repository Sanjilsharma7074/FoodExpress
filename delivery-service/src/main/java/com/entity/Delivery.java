package com.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;

@Data
@Entity
@Table(name = "deliveries")
public class Delivery {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long orderId;
    private String deliveryPerson;
    private String status; // PENDING, PICKED_UP, DELIVERED
    private Date assignedAt = new Date();
    public Delivery() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Delivery(Long id, Long orderId, String deliveryPerson, String status, Date assignedAt, Date deliveredAt) {
		super();
		this.id = id;
		this.orderId = orderId;
		this.deliveryPerson = deliveryPerson;
		this.status = status;
		this.assignedAt = assignedAt;
		this.deliveredAt = deliveredAt;
	}
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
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
	public Date getAssignedAt() {
		return assignedAt;
	}
	public void setAssignedAt(Date assignedAt) {
		this.assignedAt = assignedAt;
	}
	public Date getDeliveredAt() {
		return deliveredAt;
	}
	public void setDeliveredAt(Date deliveredAt) {
		this.deliveredAt = deliveredAt;
	}
	private Date deliveredAt;
}