package com.example.order;

import java.math.BigDecimal;

import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.JdbcTest;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@JdbcTest
@ContextConfiguration(classes = JdbcOrderRepositoryTests.JdbcConfiguration.class)
@Import(JdbcOrderRepository.class)
@Sql("/schema-h2.sql")
class JdbcOrderRepositoryTests {

	@Autowired
	private JdbcOrderRepository orders;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private PlatformTransactionManager transactionManager;

	@Test
	void shouldGenerateIdAndReadPersistedValues() {
		Order candidate = new Order("Consultation supplies", new BigDecimal("123.45"));
		Order saved = this.orders.create(candidate);

		assertThat(candidate.getId()).isNull();
		assertThat(saved.getId()).isPositive();
		Order found = this.orders.findById(saved.getId()).orElseThrow();
		assertThat(found.getDescription()).isEqualTo("Consultation supplies");
		assertThat(found.getTotalAmount()).isEqualByComparingTo("123.45");
	}

	@Test
	void shouldReturnEmptyWhenIdDoesNotExist() {
		assertThat(this.orders.findById(-1)).isEmpty();
	}

	@Test
	void shouldTreatQuotesAndSqlTextAsAParameterValue() {
		String description = "Owner's order'); DROP TABLE orders; --";
		Order saved = this.orders.create(new Order(description, new BigDecimal("2.50")));

		assertThat(this.orders.findById(saved.getId()).orElseThrow().getDescription()).isEqualTo(description);
		assertThat(this.orders.findAll()).hasSize(1);
	}

	@Test
	void shouldListOrdersInAnExplicitOrder() {
		Order first = this.orders.create(new Order("First", new BigDecimal("1.00")));
		Order second = this.orders.create(new Order("Second", new BigDecimal("2.00")));

		assertThat(this.orders.findAll()).extracting(Order::getId).containsExactly(first.getId(), second.getId());
	}

	@Test
	void shouldPreserveTheMaximumSupportedDecimalWithoutDoubleConversion() {
		Order saved = this.orders.create(new Order("Maximum", new BigDecimal("9999999999.99")));

		assertThat(this.orders.findById(saved.getId()).orElseThrow().getTotalAmount())
			.isEqualByComparingTo("9999999999.99");
	}

	@Test
	void shouldExposeDatabaseConstraintFailures() {
		assertThatThrownBy(() -> this.orders.create(new Order("Invalid", BigDecimal.ZERO)))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void shouldRejectCallerSuppliedIdsOnCreation() {
		Order candidate = new Order("Existing identity", new BigDecimal("10.00"));
		candidate.setId(123);

		assertThatThrownBy(() -> this.orders.create(candidate)).isInstanceOf(IllegalArgumentException.class);
	}

	@Test
	void shouldValidateInputBeforeJdbcBecauseJdbcDoesNotRunBeanValidation() {
		try (ValidatorFactory factory = Validation.buildDefaultValidatorFactory()) {
			Order candidate = new Order(" ", new BigDecimal("1.234"));
			assertThat(factory.getValidator().validate(candidate))
				.extracting(violation -> violation.getPropertyPath().toString())
				.containsExactlyInAnyOrder("description", "totalAmount");
			assertThat(factory.getValidator().validate(new Order("Valid", new BigDecimal("1.23")))).isEmpty();
		}
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void shouldRollBackAllWritesAfterFailureWithoutATestManagedTransaction() {
		Integer before = this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class);
		TransactionTemplate transaction = new TransactionTemplate(this.transactionManager);

		assertThatThrownBy(() -> transaction.executeWithoutResult(status -> {
			this.orders.create(new Order("First atomic write", new BigDecimal("10.00")));
			this.orders.create(new Order("Second atomic write", new BigDecimal("20.00")));
			throw new IllegalStateException("Simulated operation failure");
		})).isInstanceOf(IllegalStateException.class).hasMessage("Simulated operation failure");

		assertThat(this.jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders", Integer.class)).isEqualTo(before);
	}

	@Configuration(proxyBeanMethods = false)
	static class JdbcConfiguration {

	}

}
