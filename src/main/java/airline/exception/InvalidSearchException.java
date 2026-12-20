package airline.exception;

/** Thrown when search criteria are invalid (e.g. origin equals destination). */
public class InvalidSearchException extends RuntimeException {
    public InvalidSearchException(String message) {
        super(message);
    }
}
