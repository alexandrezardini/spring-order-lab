package com.example.springorderlab.catalog;

import java.util.List;
import java.util.Optional;

/**
 * Catalog persistence abstraction owned by this package. The in-memory implementation
 * backs it today; a JdbcTemplate implementation will be introduced later.
 */
public interface ProductRepository {

	List<Product> findAll();

	Optional<Product> findById(Long id);

	/**
	 * Persists a new product. The {@code id} of the incoming product is ignored; the
	 * repository assigns a server-generated identifier and returns the stored product.
	 */
	Product save(Product product);

}
