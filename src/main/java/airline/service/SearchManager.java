package airline.service;

import airline.exception.InvalidSearchException;
import airline.model.Flight;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Searches flights by route/date and sorts flight lists using GenericSorter.
 */
public class SearchManager {

    private final FlightManager flightManager;

    public SearchManager(FlightManager flightManager) {
        if (flightManager == null) {
            throw new IllegalArgumentException("FlightManager must not be null.");
        }
        this.flightManager = flightManager;
    }

    /**
     * Finds flights matching the given criteria.
     * Results are sorted by departure time.
     */
    public List<Flight> searchFlights(String origin, String destination, LocalDate date) {
        String from = normalize(origin);
        String to = normalize(destination);

        if (!from.isEmpty() && from.equals(to)) {
            throw new InvalidSearchException(
                    "Origin and destination must be different."
            );
        }

        List<Flight> results = new ArrayList<>();

        for (Flight flight : flightManager.getFlights()) {
            boolean originMatches =
                    from.isEmpty() || normalize(flight.getOrigin()).equals(from);

            boolean destinationMatches =
                    to.isEmpty() || normalize(flight.getDestination()).equals(to);

            boolean dateMatches =
                    date == null || flight.getDepartureTime().toLocalDate().equals(date);

            if (originMatches && destinationMatches && dateMatches) {
                results.add(flight);
            }
        }

        sortFlights(results);
        return results;
    }

    /** Finds a flight by its flight number, or returns null if none exists. */
    public Flight searchByFlightNumber(String flightNumber) {
        String key = normalize(flightNumber);

        if (key.isEmpty()) {
            throw new InvalidSearchException("Flight number must not be empty.");
        }

        for (Flight flight : flightManager.getFlights()) {
            if (normalize(flight.getFlightNumber()).equals(key)) {
                return flight;
            }
        }

        return null;
    }

    /** Sorts the original list by departure time. */
    public void sortFlights(List<Flight> flights) {
        GenericSorter.sort(flights);
    }

    /** Sorts the original list by calculated price (cheapest first). */
    public void sortFlightsByPrice(List<Flight> flights) {
        GenericSorter.sort(
                flights,
                Comparator.comparingDouble(Flight::calculatePrice)
        );
    }

    /** Sorts the original list using the supplied comparator. */
    public void sortFlights(
            List<Flight> flights,
            Comparator<? super Flight> comparator) {

        GenericSorter.sort(flights, comparator);
    }

    /** Returns a sorted copy without changing the original list. */
    public List<Flight> sortedFlights(List<Flight> flights) {
        return GenericSorter.sortedCopy(flights);
    }

    /** Returns a sorted copy using the supplied comparator. */
    public List<Flight> sortedFlights(
            List<Flight> flights,
            Comparator<Flight> comparator) {

        return GenericSorter.sortedCopy(flights, comparator);
    }

    private static String normalize(String text) {
        return text == null ? "" : text.trim().toLowerCase();
    }
}


