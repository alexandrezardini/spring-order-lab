package com.example.springorderlab.catalog;

import java.math.BigDecimal;

/**
 * Catalog product domain model. Kept persistence-agnostic so that the in-memory and
 * (later) JDBC repositories can share it.
 */
public record Product(Long id, String name, String description, BigDecimal price) {
}
