package airline.service;

import airline.model.Flight;
import airline.exception.*;
import java.util.*;
import java.time.LocalDateTime;

public class FlightManager {
    private final Map<String, Flight> flights = new LinkedHashMap<>();
    public void addFlight(Flight item) throws InvalidDataException {
        if (item == null || flights.containsKey(item.getFlightNumber()))
            throw new InvalidDataException("Null or duplicate flight");
        flights.put(item.getFlightNumber(), item);
    }
    public Flight findFlight(String id) throws FlightNotFoundException {
        Flight item = id == null ? null : flights.get(id.trim().toUpperCase(Locale.ROOT));
        if (item == null) throw new FlightNotFoundException("Flight not found: " + id);
        return item;
    }
    public List<Flight> getFlights() {
        return Collections.unmodifiableList(new ArrayList<>(flights.values()));
    }

    public void updateSchedule(String no, LocalDateTime dep, LocalDateTime arr)
            throws FlightNotFoundException, InvalidDataException {
        findFlight(no).setSchedule(dep, arr);
    }
    public void updateBasePrice(String no, double price)
            throws FlightNotFoundException, InvalidDataException {
        findFlight(no).setBasePrice(price);
    }
    public void removeFlight(String no) throws FlightNotFoundException {
        flights.remove(findFlight(no).getFlightNumber());
    }
}
