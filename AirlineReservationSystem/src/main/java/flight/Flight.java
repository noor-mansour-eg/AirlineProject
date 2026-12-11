package flight;

import java.time.LocalDateTime;

public abstract class Flight {

    private String flightNumber;
    private String origin;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double basePrice;
    private Airline airline;

    public Flight(String flightNumber, String origin,
            String destination, LocalDateTime departureTime,
            LocalDateTime arrivalTime, double basePrice,
            Airline airline) {

        if (!Double.isFinite(basePrice) || basePrice < 0)
            throw new IllegalArgumentException("Invalid price");

        if (origin.equalsIgnoreCase(destination))
            throw new IllegalArgumentException("Invalid destination");

        if (!arrivalTime.isAfter(departureTime))
            throw new IllegalArgumentException("Invalid arrival time");

        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.basePrice = basePrice;
        this.airline = airline;
    }

    public String getFlightNumber() {
        return flightNumber;
    }

    public String getOrigin() {
        return origin;
    }

    public String getDestination() {
        return destination;
    }

    public LocalDateTime getDepartureTime() {
        return departureTime;
    }

    public LocalDateTime getArrivalTime() {
        return arrivalTime;
    }

    public double getBasePrice() {
        return basePrice;
    }

    public Airline getAirline() {
        return airline;
    }

    public abstract double calculatePrice();

    public abstract String getFlightType();

    public void displayDetails() {
        System.out.println("Flight Number: " + flightNumber);
        System.out.println("Type: " + getFlightType());
        System.out.println("Airline: " + airline);
        System.out.println("From: " + origin);
        System.out.println("To: " + destination);
        System.out.println("Departure: " + departureTime);
        System.out.println("Arrival: " + arrivalTime);
        System.out.println("Price: " + calculatePrice() + " EGP");
        System.out.println("-------------------------");
    }
}