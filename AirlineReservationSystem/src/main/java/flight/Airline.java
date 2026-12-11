package flight;

public class Airline {

    private String airlineCode;
    private String airlineName;

    public Airline(String airlineCode, String airlineName) {
        this.airlineCode = airlineCode;
        this.airlineName = airlineName;
    }

    public String getAirlineCode() {
        return airlineCode;
    }

    public String getAirlineName() {
        return airlineName;
    }

    @Override
    public String toString() {
        return airlineCode + " - " + airlineName;
    }
}