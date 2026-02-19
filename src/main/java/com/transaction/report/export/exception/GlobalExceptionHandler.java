package com.transaction.report.export.exception;

import java.util.List;

import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.security.SignatureException;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.transaction.report.export.dto.response.ResponseModel;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ResponseModel<?>> handleBadRequest(BadRequestException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
				.body(new ResponseModel<>(null, ex.getMessage(), "FAILURE", HttpStatus.BAD_REQUEST.value()));
	}

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ResponseModel<?>> handleResourceNotFound(ResourceNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
				.body(new ResponseModel<>(null, ex.getMessage(), "FAILURE", HttpStatus.NOT_FOUND.value()));
	}

	@ExceptionHandler(SignatureException.class)
	public ResponseEntity<ResponseModel<?>> handleInvalidJwt(SignatureException ex) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ResponseModel<>(null,
				"Invalid JWT token. Please login again.", "FAILURE", HttpStatus.UNAUTHORIZED.value()));
	}
	@ExceptionHandler(MalformedJwtException.class)
	public ResponseEntity<ResponseModel<?>> handleMalformedJwtException(MalformedJwtException ex) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ResponseModel<>(null,
				"Authentication failed. The jwt token is invalid or malformed. Please log in again.", "FAILURE", HttpStatus.UNAUTHORIZED.value()));
	}

	@ExceptionHandler(UnauthorizedException.class)
	public ResponseEntity<ResponseModel<?>> handleUnauthorizedException(UnauthorizedException ex) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
				.body(new ResponseModel<>(null, ex.getMessage(), "FAILURE", HttpStatus.UNAUTHORIZED.value()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseModel<?>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		List<String> errors = ex.getBindingResult().getFieldErrors().stream()
				.map(err -> err.getField() + ": " + err.getDefaultMessage()).collect(Collectors.toList());

		ResponseModel<List<String>> response = new ResponseModel<>(errors, null, "FAILURE",
				HttpStatus.BAD_REQUEST.value());
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	@ExceptionHandler(ProcessingException.class)
	public ResponseEntity<ResponseModel<?>> handleProcessing(ProcessingException ex) {
		return ResponseEntity.status(HttpStatus.ACCEPTED)
				.body(new ResponseModel<>(null, ex.getMessage(), "PROCESSING", HttpStatus.ACCEPTED.value()));
	}

	@ExceptionHandler(java.io.IOException.class)
	public ResponseEntity<ResponseModel<?>> handleIOException(java.io.IOException ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseModel<>(null,
				"File processing error: " + ex.getMessage(), "FAILURE", HttpStatus.INTERNAL_SERVER_ERROR.value()));
	}

	@ExceptionHandler(org.springframework.dao.DataAccessException.class)
	public ResponseEntity<ResponseModel<?>> handleDatabaseException(Exception ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseModel<>(null,
				"Database error occurred", "FAILURE", HttpStatus.INTERNAL_SERVER_ERROR.value()));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ResponseModel<?>> handleGenericException(Exception ex) {
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ResponseModel<>(null, ex.getMessage(),
				"An unexpected error occurred", HttpStatus.INTERNAL_SERVER_ERROR.value()));
	}
}
