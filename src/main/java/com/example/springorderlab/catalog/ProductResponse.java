package com.example.springorderlab.catalog;

import java.math.BigDecimal;

/**
 * JSON representation of a {@link Product}, kept separate from the domain model so the
 * wire contract can evolve independently of persistence.
 */
public record ProductResponse(Long id, String name, String description, BigDecimal price) {

	public static ProductResponse from(final Product product) {
		return new ProductResponse(product.id(), product.name(), product.description(), product.price());
	}

}
