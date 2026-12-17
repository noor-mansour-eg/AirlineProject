package airline.exception;

public class AirlineException extends Exception {
    public AirlineException(String message) { super(message); }
    public AirlineException(String message, Throwable cause) { super(message, cause); }
}
