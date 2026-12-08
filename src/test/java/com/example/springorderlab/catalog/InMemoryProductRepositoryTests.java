package com.example.springorderlab.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryProductRepositoryTests {

	private final InMemoryProductRepository repository = new InMemoryProductRepository();

	@Test
	void loadsBothFixtureProductsOrderedById() {
		List<Product> products = this.repository.findAll();

		assertThat(products).extracting(Product::id).containsExactly(1L, 2L);
		assertThat(products).extracting(Product::name).containsExactly("Keyboard", "Mouse");
	}

	@Test
	void findsExistingProductById() {
		Optional<Product> product = this.repository.findById(2L);

		assertThat(product).hasValueSatisfying(found -> {
			assertThat(found.name()).isEqualTo("Mouse");
			assertThat(found.price()).isEqualByComparingTo("79.90");
		});
	}

	@Test
	void returnsEmptyForUnknownId() {
		assertThat(this.repository.findById(99L)).isEmpty();
	}

	@Test
	void savesNewProductWithServerGeneratedId() {
		Product saved = this.repository.save(new Product(null, "Monitor", "27 inch display", new BigDecimal("899.00")));

		assertThat(saved.id()).isEqualTo(3L);
		assertThat(this.repository.findById(3L)).hasValueSatisfying(found -> {
			assertThat(found.name()).isEqualTo("Monitor");
			assertThat(found.price()).isEqualByComparingTo("899.00");
		});
	}

	@Test
	void ignoresClientSuppliedIdWhenSaving() {
		Product saved = this.repository.save(new Product(99L, "Webcam", "1080p", new BigDecimal("129.00")));

		assertThat(saved.id()).isEqualTo(3L);
		assertThat(this.repository.findById(99L)).isEmpty();
	}

}
