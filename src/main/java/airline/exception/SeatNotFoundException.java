package airline.exception;

public class SeatNotFoundException extends AirlineException {
    public SeatNotFoundException(String message) { super(message); }
    public SeatNotFoundException(String message, Throwable cause) { super(message, cause); }
}
