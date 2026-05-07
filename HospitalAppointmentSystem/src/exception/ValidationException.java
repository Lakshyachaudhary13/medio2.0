package exception;

public class ValidationException extends Exception {
    private final String field;

    public ValidationException(String message) {
        super(message);
        this.field = "";
    }

    public ValidationException(String field, String message) {
        super(message);
        this.field = field;
    }

    public String getField() { return field; }
}
