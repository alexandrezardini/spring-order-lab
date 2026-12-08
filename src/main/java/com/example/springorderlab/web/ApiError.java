package com.example.springorderlab.web;

/**
 * Standardized error payload returned for every failed request: a stable, machine
 * readable {@code code} and a human readable {@code message}.
 */
public record ApiError(String code, String message) {
}
