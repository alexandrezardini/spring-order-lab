package com.example.order;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class Order {

	private Integer id;

	@NotBlank
	@Size(max = 80)
	private String description;

	@NotNull
	@DecimalMin(value = "0", inclusive = false)
	@Digits(integer = 10, fraction = 2)
	private BigDecimal totalAmount;

	public Order() {
	}

	public Order(String description, BigDecimal totalAmount) {
		this.description = description;
		this.totalAmount = totalAmount;
	}

	public Integer getId() {
		return this.id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getDescription() {
		return this.description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public BigDecimal getTotalAmount() {
		return this.totalAmount;
	}

	public void setTotalAmount(BigDecimal totalAmount) {
		this.totalAmount = totalAmount;
	}

}
