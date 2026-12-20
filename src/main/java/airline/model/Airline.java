package airline.model;

import airline.exception.InvalidDataException;

public class Airline {
    private final String airlineCode, airlineName;

    public Airline(String code, String name) throws InvalidDataException {
        if (code == null || code.trim().isEmpty() || name == null || name.trim().isEmpty())
            throw new InvalidDataException("Airline code and name are required");
        airlineCode = code.trim().toUpperCase(java.util.Locale.ROOT);
        airlineName = name.trim();
    }
    public String getAirlineCode() { return airlineCode; }
    public String getAirlineName() { return airlineName; }
    @Override public boolean equals(Object o) {
        return o instanceof Airline && airlineCode.equals(((Airline)o).airlineCode);
    }
    @Override public int hashCode() { return airlineCode.hashCode(); }
}
