
package exception;
 

public class PassengerNotFoundException extends Exception {
    public PassengerNotFoundException(int passengerId) {
        super("Passenger not found: " + passengerId);
    }
}