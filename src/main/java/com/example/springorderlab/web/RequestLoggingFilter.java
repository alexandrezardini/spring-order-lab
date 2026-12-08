package com.example.springorderlab.web;

import java.io.IOException;
import java.util.UUID;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * Logs one line per request with the method, path, response status, duration and a
 * request identifier. The id is taken from the {@code X-Request-Id} header when present
 * (so callers can correlate) or generated, echoed back on the response, and exposed to
 * the logging pattern through the MDC.
 */
@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

	private static final String REQUEST_ID_HEADER = "X-Request-Id";

	private static final String REQUEST_ID_MDC_KEY = "requestId";

	private static final Logger logger = LoggerFactory.getLogger(RequestLoggingFilter.class);

	@Override
	protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response,
			final FilterChain filterChain) throws ServletException, IOException {
		final String requestId = resolveRequestId(request);
		MDC.put(REQUEST_ID_MDC_KEY, requestId);
		response.setHeader(REQUEST_ID_HEADER, requestId);
		final long startNanos = System.nanoTime();
		try {
			filterChain.doFilter(request, response);
		}
		finally {
			final long durationMs = (System.nanoTime() - startNanos) / 1_000_000;
			logger.info("method={} path={} status={} durationMs={} requestId={}", request.getMethod(),
					request.getRequestURI(), response.getStatus(), durationMs, requestId);
			MDC.remove(REQUEST_ID_MDC_KEY);
		}
	}

	private String resolveRequestId(final HttpServletRequest request) {
		final String incoming = request.getHeader(REQUEST_ID_HEADER);
		return StringUtils.hasText(incoming) ? incoming : UUID.randomUUID().toString();
	}

}
