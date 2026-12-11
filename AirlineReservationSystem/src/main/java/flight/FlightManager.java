package flight;

import java.util.ArrayList;

public class FlightManager {

    private ArrayList<Flight> flights = new ArrayList<>();
    private ArrayList<Airline> airlines = new ArrayList<>();

    public void addAirline(Airline airline) {
        for (Airline a : airlines) {
            if (a.getAirlineCode().equalsIgnoreCase(
                    airline.getAirlineCode()))
                throw new IllegalArgumentException("Airline already exists");
        }

        airlines.add(airline);
    }

    public void addFlight(Flight flight) {
        if (findFlight(flight.getFlightNumber()) != null)
            throw new IllegalArgumentException("Flight already exists");

        flights.add(flight);
    }

    public Flight findFlight(String flightNumber) {
        for (Flight f : flights) {
            if (f.getFlightNumber().equalsIgnoreCase(flightNumber))
                return f;
        }

        return null;
    }

    public boolean removeFlight(String flightNumber) {
        Flight f = findFlight(flightNumber);

        if (f == null)
            return false;

        return flights.remove(f);
    }

    public boolean updateFlight(String flightNumber, Flight newFlight) {
        Flight oldFlight = findFlight(flightNumber);

        if (oldFlight == null)
            return false;

        if (!flightNumber.equalsIgnoreCase(newFlight.getFlightNumber()))
            throw new IllegalArgumentException("Cannot change flight number");

        flights.set(flights.indexOf(oldFlight), newFlight);
        return true;
    }

    public void displayAllFlights() {
        for (Flight f : flights)
            f.displayDetails();
    }

    public ArrayList<Flight> getFlights() {
        return new ArrayList<>(flights);
    }

    public ArrayList<Airline> getAirlines() {
        return new ArrayList<>(airlines);
    }
}