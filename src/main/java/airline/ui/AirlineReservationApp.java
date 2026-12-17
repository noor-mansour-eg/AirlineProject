package airline.ui;

import airline.service.AirlineReservationSystem;

public class AirlineReservationApp {
    public static void main(String[] args) {
        new ConsoleUI(new AirlineReservationSystem()).run();
    }
}
