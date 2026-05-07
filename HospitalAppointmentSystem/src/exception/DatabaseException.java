package exception;

public class DatabaseException extends RuntimeException {
    private final int errorCode;

    public DatabaseException(String message) {
        super(message);
        this.errorCode = 0;
    }

    public DatabaseException(String message, int errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public DatabaseException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = 0;
    }

    public int getErrorCode() { return errorCode; }
}
