package com.dto;

import lombok.Data;

@Data
public class RestaurantDto {
    private String name;
    private String address;
    private String cuisine;
    private String phone;
    private double rating;
	public RestaurantDto(String name, String address, String cuisine, String phone, double rating) {
		super();
		this.name = name;
		this.address = address;
		this.cuisine = cuisine;
		this.phone = phone;
		this.rating = rating;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public String getCuisine() {
		return cuisine;
	}
	public void setCuisine(String cuisine) {
		this.cuisine = cuisine;
	}
	public String getPhone() {
		return phone;
	}
	public void setPhone(String phone) {
		this.phone = phone;
	}
	public double getRating() {
		return rating;
	}
	public void setRating(double rating) {
		this.rating = rating;
	}
    
}
