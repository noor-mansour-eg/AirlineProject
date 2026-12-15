package manager;
 
import exception.InvalidPassengerException;
import exception.PassengerNotFoundException;
import model.Passenger;
 
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
 

public class PassengerManager {
 
    private final Map<Integer, Passenger> passengers = new LinkedHashMap<>();
    private int nextId = 1;
 
   
    public Passenger registerPassenger(String fullName, String email,
                                       String phone, String passportNumber)
            throws InvalidPassengerException {
        Passenger passenger = new Passenger(nextId, fullName, email, phone, passportNumber);
        addPassenger(passenger);
        return passenger;
    }
 
    
    public void addPassenger(Passenger passenger) throws InvalidPassengerException {
        if (passenger == null) {
            throw new InvalidPassengerException("Passenger must not be null.");
        }
        if (passengers.containsKey(passenger.getPassengerId())) {
            throw new InvalidPassengerException(
                    "A passenger with ID " + passenger.getPassengerId() + " already exists.");
        }
        checkDuplicateEmail(passenger.getEmail(), -1);
        checkDuplicatePassport(passenger.getPassportNumber(), -1);
 
        passengers.put(passenger.getPassengerId(), passenger);
        if (passenger.getPassengerId() >= nextId) {
            nextId = passenger.getPassengerId() + 1;
        }
    }
 
    public Passenger findPassenger(int passengerId) throws PassengerNotFoundException {
        Passenger passenger = passengers.get(passengerId);
        if (passenger == null) {
            throw new PassengerNotFoundException(passengerId);
        }
        return passenger;
    }
 
   
    public void updatePassengerDetails(int passengerId, String fullName, String email, String phone)
            throws PassengerNotFoundException, InvalidPassengerException {
        Passenger passenger = findPassenger(passengerId);
        if (email != null) {
            checkDuplicateEmail(email.trim(), passengerId);
        }
        passenger.updateDetails(fullName, email, phone);
    }
 
   
    public void removePassenger(int passengerId) throws PassengerNotFoundException {
        if (passengers.remove(passengerId) == null) {
            throw new PassengerNotFoundException(passengerId);
        }
    }
 
    public boolean hasPassenger(int passengerId) {
        return passengers.containsKey(passengerId);
    }
 
    public int getPassengerCount() {
        return passengers.size();
    }
 
   
    public List<Passenger> getAllPassengers() {
        return List.copyOf(passengers.values());
    }
 
    // 
 
    private void checkDuplicateEmail(String email, int ignoreId) throws InvalidPassengerException {
        for (Passenger p : passengers.values()) {
            if (p.getPassengerId() != ignoreId && p.getEmail().equalsIgnoreCase(email)) {
                throw new InvalidPassengerException("Email already registered: " + email);
            }
        }
    }
 
    private void checkDuplicatePassport(String passport, int ignoreId) throws InvalidPassengerException {
        if (passport == null) return;
        for (Passenger p : passengers.values()) {
            if (p.getPassengerId() != ignoreId && passport.equals(p.getPassportNumber())) {
                throw new InvalidPassengerException("Passport already registered: " + passport);
            }
        }
    }
}