package flight;

import java.time.LocalDateTime;

public class AirlineReservationSystem {

    public static void main(String[] args) {

        FlightManager manager = new FlightManager();

        try {
            Airline airline = new Airline("MS", "EgyptAir");
            manager.addAirline(airline);

            Flight f1 = new DomesticFlight(
                    "MS101", "Cairo", "Luxor",
                    LocalDateTime.of(2026, 12, 25, 8, 0),
                    LocalDateTime.of(2026, 12, 25, 9, 0),
                    3000, airline, 200);

            Flight f2 = new InternationalFlight(
                    "MS202", "Cairo", "London",
                    LocalDateTime.of(2026, 12, 25, 10, 0),
                    LocalDateTime.of(2026, 12, 25, 15, 0),
                    8000, airline, 1000);

            manager.addFlight(f1);
            manager.addFlight(f2);

            System.out.println("ALL FLIGHTS");
            manager.displayAllFlights();

            System.out.println("SEARCH RESULT");
            Flight found = manager.findFlight("MS101");

            if (found != null)
                found.displayDetails();
            else
                System.out.println("Flight not found");

            System.out.println("REMOVING MS101");

            if (manager.removeFlight("MS101"))
                System.out.println("Flight removed successfully");

            manager.displayAllFlights();

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}