package com.dto;

import lombok.Data;

@Data
public class MenuItemDto {
    private Long restaurantId;
    private String name;
    private String description;
    public MenuItemDto() {
		super();
		// TODO Auto-generated constructor stub
	}
	public MenuItemDto(Long restaurantId, String name, String description, double price, boolean available) {
		super();
		this.restaurantId = restaurantId;
		this.name = name;
		this.description = description;
		this.price = price;
		this.available = available;
	}
	public Long getRestaurantId() {
		return restaurantId;
	}
	public void setRestaurantId(Long restaurantId) {
		this.restaurantId = restaurantId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public double getPrice() {
		return price;
	}
	public void setPrice(double price) {
		this.price = price;
	}
	public boolean isAvailable() {
		return available;
	}
	public void setAvailable(boolean available) {
		this.available = available;
	}
	private double price;
    private boolean available;
}