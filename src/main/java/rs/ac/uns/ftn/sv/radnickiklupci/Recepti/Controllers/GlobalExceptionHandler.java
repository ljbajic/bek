package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	public record ApiError(String message, Map<String, String> errors) {};
	
	@ExceptionHandler(BadFormException.class)
    public ResponseEntity<ApiError> handleBadForm(BadFormException ex) {
    	return new ResponseEntity<ApiError>(new ApiError(ex.getMessage(), ex.getFieldErrors()), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> 
            errors.put(error.getField(), error.getDefaultMessage())
        );
    	return new ResponseEntity<ApiError>(new ApiError(ex.getMessage(), errors), HttpStatus.BAD_REQUEST);
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
    	return new ResponseEntity<ApiError>(HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> handleResponseStatus(ResponseStatusException ex) {
    	return new ResponseEntity<ApiError>(
    			new ApiError(ex.getReason(), Map.of()),
    			ex.getStatusCode());
    }
}