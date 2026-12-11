package flight;

import java.time.LocalDateTime;

public class InternationalFlight extends Flight {

    private double internationalTax;

    public InternationalFlight(String flightNumber, String origin,
            String destination, LocalDateTime departureTime,
            LocalDateTime arrivalTime, double basePrice,
            Airline airline, double internationalTax) {

        super(flightNumber, origin, destination,
              departureTime, arrivalTime, basePrice, airline);

        if (!Double.isFinite(internationalTax) || internationalTax < 0)
            throw new IllegalArgumentException("Invalid tax");

        this.internationalTax = internationalTax;
    }

    @Override
    public double calculatePrice() {
        return getBasePrice() + internationalTax;
    }

    @Override
    public String getFlightType() {
        return "International Flight";
    }
}