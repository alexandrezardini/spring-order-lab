package com.example.order;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.JdbcUpdateAffectedIncorrectNumberOfRowsException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class JdbcOrderRepository {

	private static final String INSERT_SQL = "INSERT INTO orders (description, total_amount) VALUES (?, ?)";

	private static final String SELECT_COLUMNS = "SELECT id, description, total_amount FROM orders";

	private static final RowMapper<Order> ROW_MAPPER = (resultSet, rowNumber) -> {
		Order order = new Order(resultSet.getString("description"), resultSet.getBigDecimal("total_amount"));
		order.setId(resultSet.getInt("id"));
		return order;
	};

	private final JdbcTemplate jdbcTemplate;

	public JdbcOrderRepository(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public Optional<Order> findById(Integer id) {
		Objects.requireNonNull(id, "id is required");
		try {
			return Optional
				.ofNullable(this.jdbcTemplate.queryForObject(SELECT_COLUMNS + " WHERE id = ?", ROW_MAPPER, id));
		}
		catch (EmptyResultDataAccessException exception) {
			return Optional.empty();
		}
	}

	public List<Order> findAll() {
		return this.jdbcTemplate.query(SELECT_COLUMNS + " ORDER BY id", ROW_MAPPER);
	}

	@Transactional
	public Order create(Order order) {
		Objects.requireNonNull(order, "order is required");
		if (order.getId() != null) {
			throw new IllegalArgumentException("A new order must not have an ID");
		}
		KeyHolder generatedKey = new GeneratedKeyHolder();
		int affected = this.jdbcTemplate.update(connection -> {
			PreparedStatement statement = connection.prepareStatement(INSERT_SQL, new String[] { "id" });
			statement.setString(1, order.getDescription());
			statement.setBigDecimal(2, order.getTotalAmount());
			return statement;
		}, generatedKey);
		if (affected != 1) {
			throw new JdbcUpdateAffectedIncorrectNumberOfRowsException(INSERT_SQL, 1, affected);
		}
		Number id = generatedKey.getKey();
		if (id == null) {
			throw new IllegalStateException("The JDBC driver did not return the generated order ID");
		}
		Order created = new Order(order.getDescription(), order.getTotalAmount());
		created.setId(Math.toIntExact(id.longValue()));
		return created;
	}

}
