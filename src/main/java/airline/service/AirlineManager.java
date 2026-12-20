package airline.service;

import airline.model.Airline;
import airline.exception.*;
import java.util.*;


public class AirlineManager {
    private final Map<String, Airline> airlines = new LinkedHashMap<>();
    public void addAirline(Airline item) throws InvalidDataException {
        if (item == null || airlines.containsKey(item.getAirlineCode()))
            throw new InvalidDataException("Null or duplicate airline");
        airlines.put(item.getAirlineCode(), item);
    }
    public Airline findAirline(String id) throws AirlineNotFoundException {
        Airline item = id == null ? null : airlines.get(id.trim().toUpperCase(Locale.ROOT));
        if (item == null) throw new AirlineNotFoundException("Airline not found: " + id);
        return item;
    }
    public List<Airline> getAirlines() {
        return Collections.unmodifiableList(new ArrayList<>(airlines.values()));
    }
}
