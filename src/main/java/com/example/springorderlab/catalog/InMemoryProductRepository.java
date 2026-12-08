package com.example.springorderlab.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

/**
 * In-memory {@link ProductRepository} seeded with the catalog fixture. Replaced by a
 * JdbcTemplate-backed implementation later.
 */
@Repository
public class InMemoryProductRepository implements ProductRepository {

	private final ConcurrentMap<Long, Product> products = new ConcurrentHashMap<>();

	private final AtomicLong sequence = new AtomicLong();

	public InMemoryProductRepository() {
		for (final Product product : fixture()) {
			this.products.put(product.id(), product);
			this.sequence.accumulateAndGet(product.id(), Math::max);
		}
	}

	private static List<Product> fixture() {
		return List.of(new Product(1L, "Keyboard", "Mechanical keyboard with brown switches", new BigDecimal("149.90")),
				new Product(2L, "Mouse", "Wireless ergonomic mouse", new BigDecimal("79.90")));
	}

	@Override
	public List<Product> findAll() {
		return this.products.values().stream().sorted((left, right) -> left.id().compareTo(right.id())).toList();
	}

	@Override
	public Optional<Product> findById(final Long id) {
		return Optional.ofNullable(this.products.get(id));
	}

	@Override
	public Product save(final Product product) {
		final long id = this.sequence.incrementAndGet();
		final Product stored = new Product(id, product.name(), product.description(), product.price());
		this.products.put(id, stored);
		return stored;
	}

}
