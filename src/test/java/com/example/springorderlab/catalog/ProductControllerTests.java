package com.example.springorderlab.catalog;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Web-layer tests for {@link ProductController}, mirroring the Petclinic
 * {@code OwnerControllerTests} seam: a {@link WebMvcTest} slice, the repository supplied
 * as a {@link MockitoBean}, common stubbing in {@link #setup()}, and both the success and
 * error branch of every endpoint.
 */
@WebMvcTest(ProductController.class)
class ProductControllerTests {

	private static final long TEST_PRODUCT_ID = 1L;

	private static final long UNKNOWN_PRODUCT_ID = 99L;

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private ProductRepository productRepository;

	@BeforeEach
	void setup() {
		Product keyboard = new Product(TEST_PRODUCT_ID, "Keyboard", "Mechanical keyboard", new BigDecimal("149.90"));
		given(this.productRepository.findAll()).willReturn(List.of(keyboard));
		given(this.productRepository.findById(TEST_PRODUCT_ID)).willReturn(Optional.of(keyboard));
		given(this.productRepository.findById(UNKNOWN_PRODUCT_ID)).willReturn(Optional.empty());
		given(this.productRepository.save(any()))
			.willReturn(new Product(3L, "Monitor", "27 inch display", new BigDecimal("899.00")));
	}

	// --- success ---

	@Test
	void listsAllProductsAsJson() throws Exception {
		this.mockMvc.perform(get("/api/products"))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$[0].id").value(1))
			.andExpect(jsonPath("$[0].name").value("Keyboard"))
			.andExpect(jsonPath("$[0].price").value(149.90));
	}

	@Test
	void returnsSingleProductById() throws Exception {
		this.mockMvc.perform(get("/api/products/1"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.id").value(1))
			.andExpect(jsonPath("$.name").value("Keyboard"));
	}

	@Test
	void createsProductWithServerGeneratedId() throws Exception {
		this.mockMvc
			.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Monitor\",\"description\":\"27 inch display\",\"price\":899.00}"))
			.andExpect(status().isCreated())
			.andExpect(header().string("Location", "http://localhost/api/products/3"))
			.andExpect(jsonPath("$.id").value(3))
			.andExpect(jsonPath("$.name").value("Monitor"));
	}

	// --- error ---

	@Test
	void returnsNotFoundForUnknownProduct() throws Exception {
		this.mockMvc.perform(get("/api/products/99"))
			.andExpect(status().isNotFound())
			.andExpect(jsonPath("$.code").value("NOT_FOUND"))
			.andExpect(jsonPath("$.message").value("Product 99 not found"));
	}

	@Test
	void rejectsBlankName() throws Exception {
		this.mockMvc
			.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"  \",\"price\":10.00}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
			.andExpect(jsonPath("$.message").value(containsString("name")));
	}

	@Test
	void rejectsNegativePrice() throws Exception {
		this.mockMvc
			.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Monitor\",\"price\":-1.00}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
			.andExpect(jsonPath("$.message").value(containsString("price")));
	}

	@Test
	void rejectsMalformedContent() throws Exception {
		this.mockMvc.perform(post("/api/products").contentType(MediaType.APPLICATION_JSON).content("{ not json "))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("MALFORMED_REQUEST"));
	}

}
