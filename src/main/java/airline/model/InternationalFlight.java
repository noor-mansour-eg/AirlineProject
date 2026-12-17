package airline.model;

import airline.exception.*;
import java.time.LocalDateTime;

public class InternationalFlight extends Flight {
    private final double internationalTax;
    public InternationalFlight(String flightNumber, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime, double basePrice,
            Airline airline, double internationalTax) throws InvalidDataException {
        super(flightNumber, origin, destination, departureTime, arrivalTime, basePrice, airline);
        if (!Double.isFinite(internationalTax) || internationalTax < 0)
            throw new InvalidDataException("Invalid internationalTax");
        this.internationalTax = internationalTax;
    }
    @Override public double calculatePrice() { return getBasePrice() + internationalTax; }
    @Override public String getFlightType() { return "INTERNATIONAL"; }
    @Override public void validatePassenger(Passenger p) throws InvalidPassengerException {
        if (p == null || !p.hasPassport())
            throw new InvalidPassengerException("International flight requires a passenger with a passport");
    }
}
