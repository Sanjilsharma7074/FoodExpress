package com.orderservice.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "order_items")
public class OrderItem {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "order_id")
  private Order order;

  @NotNull
  @Column(name = "menu_item_id")
  private Long menuItemId;

  @NotBlank
  @Size(max = 200)
  @Column(name = "item_name")
  private String itemName;

  @NotNull
  @DecimalMin(value = "0.0", inclusive = false)
  @Column(name = "price")
  private BigDecimal price;

  @NotNull
  @Min(1)
  @Column(name = "quantity")
  private Integer quantity;

  @NotNull
  @DecimalMin(value = "0.0", inclusive = false)
  @Column(name = "subtotal")
  private BigDecimal subtotal;

  @Size(max = 500)
  @Column(name = "special_instructions")
  private String specialInstructions;

  // Constructors
  public OrderItem() {
  }

  public OrderItem(Order order, Long menuItemId, String itemName, BigDecimal price, Integer quantity) {
    this.order = order;
    this.menuItemId = menuItemId;
    this.itemName = itemName;
    this.price = price;
    this.quantity = quantity;
    this.subtotal = price.multiply(new BigDecimal(quantity));
  }

  // Getters and Setters
  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public Order getOrder() {
    return order;
  }

  public void setOrder(Order order) {
    this.order = order;
  }

  public Long getMenuItemId() {
    return menuItemId;
  }

  public void setMenuItemId(Long menuItemId) {
    this.menuItemId = menuItemId;
  }

  public String getItemName() {
    return itemName;
  }

  public void setItemName(String itemName) {
    this.itemName = itemName;
  }

  public BigDecimal getPrice() {
    return price;
  }

  public void setPrice(BigDecimal price) {
    this.price = price;
    if (this.quantity != null) {
      this.subtotal = price.multiply(new BigDecimal(this.quantity));
    }
  }

  public Integer getQuantity() {
    return quantity;
  }

  public void setQuantity(Integer quantity) {
    this.quantity = quantity;
    if (this.price != null) {
      this.subtotal = this.price.multiply(new BigDecimal(quantity));
    }
  }

  public BigDecimal getSubtotal() {
    return subtotal;
  }

  public void setSubtotal(BigDecimal subtotal) {
    this.subtotal = subtotal;
  }

  public String getSpecialInstructions() {
    return specialInstructions;
  }

  public void setSpecialInstructions(String specialInstructions) {
    this.specialInstructions = specialInstructions;
  }
}