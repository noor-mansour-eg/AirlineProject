package airline.model;

import airline.exception.*;
import java.time.*;
import java.util.*;

public abstract class Flight implements Comparable<Flight>, PriceCalculable {
    private final String flightNumber, origin, destination;
    private LocalDateTime departureTime, arrivalTime;
    private double basePrice;
    private final Airline airline;
    private final List<Seat> seats = new ArrayList<>();

    protected Flight(String flightNumber, String origin, String destination,
            LocalDateTime departureTime, LocalDateTime arrivalTime,
            double basePrice, Airline airline) throws InvalidDataException {
        if (blank(flightNumber) || blank(origin) || blank(destination) || airline == null)
            throw new InvalidDataException("Flight number, route and airline are required");
        this.flightNumber = flightNumber.trim().toUpperCase(Locale.ROOT);
        this.origin = origin.trim();
        this.destination = destination.trim();
        if (this.origin.equalsIgnoreCase(this.destination))
            throw new InvalidDataException("Origin and destination must differ");
        this.airline = airline;
        setSchedule(departureTime, arrivalTime);
        setBasePrice(basePrice);
    }
    private static boolean blank(String s) { return s == null || s.trim().isEmpty(); }
    public String getFlightNumber() { return flightNumber; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public double getBasePrice() { return basePrice; }
    public Airline getAirline() { return airline; }
    public abstract double calculatePrice();
    public abstract String getFlightType();
    public abstract void validatePassenger(Passenger p) throws InvalidPassengerException;

    public void setSchedule(LocalDateTime dep, LocalDateTime arr) throws InvalidDataException {
        if (dep == null || arr == null || !arr.isAfter(dep))
            throw new InvalidDataException("Arrival must be after departure");
        departureTime = dep;
        arrivalTime = arr;
    }
    public void setBasePrice(double price) throws InvalidDataException {
        if (!Double.isFinite(price) || price <= 0)
            throw new InvalidDataException("Base price must be positive and finite");
        basePrice = price;
    }
    public void addSeat(Seat s) throws InvalidDataException {
        if (s == null || s.owner != null)
            throw new InvalidDataException("Seat is null or already owned");
        for (Seat existing : seats)
            if (existing.getSeatNumber().equalsIgnoreCase(s.getSeatNumber()))
                throw new InvalidDataException("Duplicate seat number");
        seats.add(s);
        s.owner = this;
    }
    public Seat findSeat(String seatNumber) throws SeatNotFoundException {
        for (Seat s : seats)
            if (s.getSeatNumber().equalsIgnoreCase(seatNumber)) return s;
        throw new SeatNotFoundException("Seat not found: " + seatNumber);
    }
    public List<Seat> getSeats() { return Collections.unmodifiableList(new ArrayList<>(seats)); }
    public List<Seat> getAvailableSeats() {
        List<Seat> available = new ArrayList<>();
        for (Seat s : seats) if (s.isAvailable()) available.add(s);
        return Collections.unmodifiableList(available);
    }
    public Duration getDuration() { return Duration.between(departureTime, arrivalTime); }
    public String getDetails() {
        return flightNumber + " | " + getFlightType() + " | " + airline.getAirlineName()
            + " | " + origin + " -> " + destination + " | " + departureTime
            + " -> " + arrivalTime + " | " + calculatePrice() + " EGP";
    }
    @Override public int compareTo(Flight other) {
        int result = Double.compare(calculatePrice(), other.calculatePrice());
        return result != 0 ? result : flightNumber.compareTo(other.flightNumber);
    }
    @Override public boolean equals(Object o) {
        return o instanceof Flight && flightNumber.equals(((Flight)o).flightNumber);
    }
    @Override public int hashCode() { return flightNumber.hashCode(); }
}
