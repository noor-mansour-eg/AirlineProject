package airline.exception;

public class FlightNotFoundException extends AirlineException {
    public FlightNotFoundException(String message) { super(message); }
    public FlightNotFoundException(String message, Throwable cause) { super(message, cause); }
}
