package flight;

import java.time.LocalDateTime;

public class DomesticFlight extends Flight {

    private double serviceFee;

    public DomesticFlight(String flightNumber, String origin,
            String destination, LocalDateTime departureTime,
            LocalDateTime arrivalTime, double basePrice,
            Airline airline, double serviceFee) {

        super(flightNumber, origin, destination,
              departureTime, arrivalTime, basePrice, airline);

        if (!Double.isFinite(serviceFee) || serviceFee < 0)
            throw new IllegalArgumentException("Invalid service fee");

        this.serviceFee = serviceFee;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() + serviceFee;
    }

    @Override
    public String getFlightType() {
        return "Domestic Flight";
    }
}