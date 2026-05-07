package exception;

public class AppointmentException extends Exception {
    public enum Type {
        DOUBLE_BOOKING,
        INVALID_DATE,
        DOCTOR_UNAVAILABLE,
        ALREADY_CANCELLED,
        UNAUTHORIZED
    }

    private final Type type;

    public AppointmentException(String message, Type type) {
        super(message);
        this.type = type;
    }

    public Type getType() { return type; }
}
