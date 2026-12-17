package airline.exception;

public class OperationNotAllowedException extends AirlineException {
    public OperationNotAllowedException(String message) { super(message); }
    public OperationNotAllowedException(String message, Throwable cause) { super(message, cause); }
}
