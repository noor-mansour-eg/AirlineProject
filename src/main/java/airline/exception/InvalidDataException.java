package airline.exception;

public class InvalidDataException extends AirlineException {
    public InvalidDataException(String message) { super(message); }
    public InvalidDataException(String message, Throwable cause) { super(message, cause); }
}
