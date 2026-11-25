package rs.ac.uns.ftn.sv.radnickiklupci.Exceptions;

import java.util.Map;

public class BadFormException extends RuntimeException {
    private final Map<String, String> fieldErrors;

    public BadFormException(String message, Map<String, String> fieldErrors) {
        super(message);
        this.fieldErrors = fieldErrors;
    }

    public Map<String, String> getFieldErrors() {
        return fieldErrors;
    }
}