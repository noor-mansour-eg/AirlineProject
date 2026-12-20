package airline.exception;

public class AirlineNotFoundException extends AirlineException {
    public AirlineNotFoundException(String message) { super(message); }
    public AirlineNotFoundException(String message, Throwable cause) { super(message, cause); }
}
