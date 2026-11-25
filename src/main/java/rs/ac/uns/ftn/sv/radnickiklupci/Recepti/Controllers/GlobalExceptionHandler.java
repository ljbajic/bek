package rs.ac.uns.ftn.sv.radnickiklupci.Recepti.Controllers;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import rs.ac.uns.ftn.sv.radnickiklupci.Exceptions.BadFormException;

@RestControllerAdvice
public class GlobalExceptionHandler {
	public record ApiError(String message, Map<String, String> errors) {};
	
    @ExceptionHandler(BadFormException.class)
    public ResponseEntity<ApiError> handleBadForm(BadFormException ex) {
    	return new ResponseEntity<ApiError>(new ApiError(ex.getMessage(), ex.getFieldErrors()), HttpStatus.CONFLICT);
    }
    
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiError> handleBadCredentials(BadCredentialsException ex) {
    	return new ResponseEntity<ApiError>(HttpStatus.UNAUTHORIZED);
    }
}