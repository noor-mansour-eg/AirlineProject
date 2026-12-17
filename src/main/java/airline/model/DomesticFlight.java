package airline.model;

import airline.exception.*;
import java.time.LocalDateTime;

public class DomesticFlight extends Flight {
    private final double serviceFee;
    public DomesticFlight(String flightNumber, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double basePrice,
            Airline airline, double serviceFee) throws InvalidDataException {
        super(flightNumber, origin, destination, departureTime, arrivalTime, basePrice, airline);
        if (!Double.isFinite(serviceFee) || serviceFee < 0)
            throw new InvalidDataException("Invalid serviceFee");
        this.serviceFee = serviceFee;
    }
    @Override public double calculatePrice() { return getBasePrice() + serviceFee; }
    @Override public String getFlightType() { return "DOMESTIC"; }
    @Override public void validatePassenger(Passenger p) throws InvalidPassengerException {
        if (p == null)
            throw new InvalidPassengerException("Passenger is required");
    }
}
