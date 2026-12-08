package com.example.springorderlab.catalog;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * JSON catalog endpoint. Depends only on the {@link ProductRepository} abstraction,
 * injected through the constructor.
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

	private final ProductRepository productRepository;

	public ProductController(final ProductRepository productRepository) {
		this.productRepository = productRepository;
	}

	@GetMapping
	public List<ProductResponse> listProducts() {
		return this.productRepository.findAll().stream().map(ProductResponse::from).toList();
	}

	@GetMapping("/{id}")
	public ProductResponse getProduct(@PathVariable final Long id) {
		return this.productRepository.findById(id)
			.map(ProductResponse::from)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product " + id + " not found"));
	}

	@PostMapping
	public ResponseEntity<ProductResponse> createProduct(@Valid @RequestBody final CreateProductRequest request,
			final UriComponentsBuilder uriBuilder) {
		final Product saved = this.productRepository.save(request.toProduct());
		final URI location = uriBuilder.path("/api/products/{id}").buildAndExpand(saved.id()).toUri();
		return ResponseEntity.created(location).body(ProductResponse.from(saved));
	}

}
