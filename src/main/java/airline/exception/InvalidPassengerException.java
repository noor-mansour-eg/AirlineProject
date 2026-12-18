package airline.exception;

public class InvalidPassengerException extends AirlineException {

    public InvalidPassengerException(String message) {
        super(message);
    }

    public InvalidPassengerException(String message, Throwable cause) {
        super(message, cause);
    }
}
