package airline.ui;

import airline.model.*;
import airline.service.AirlineReservationSystem;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Demo data so the application can be shown without typing everything in. */
final class SampleData {

    private SampleData() { }

    static void fill(AirlineReservationSystem sys) throws Exception {
        Airline eg = new Airline("MS", "EgyptAir");
        Airline lh = new Airline("LH", "Lufthansa");
        Airline qr = new Airline("QR", "Qatar Airways");
        sys.addAirline(eg);
        sys.addAirline(lh);
        sys.addAirline(qr);

        flight(sys, new DomesticFlight("MS100", "Cairo", "Luxor", at(1, 6, 0), at(1, 7, 10), 900, eg, 100));
        flight(sys, new DomesticFlight("MS300", "Cairo", "Luxor", at(1, 18, 0), at(1, 19, 10), 750, eg, 100));
        flight(sys, new DomesticFlight("MS410", "Cairo", "Aswan", at(2, 9, 30), at(2, 11, 0), 1100, eg, 120));
        flight(sys, new DomesticFlight("MS520", "Cairo", "Sharm El Sheikh", at(3, 14, 0), at(3, 15, 15), 950, eg, 90));
        flight(sys, new InternationalFlight("LH580", "Cairo", "Frankfurt", at(2, 8, 0), at(2, 12, 0), 6500, lh, 800));
        flight(sys, new InternationalFlight("QR1302", "Cairo", "Doha", at(4, 22, 15), at(5, 2, 0), 5200, qr, 650));
        flight(sys, new InternationalFlight("MS777", "Cairo", "Paris", at(5, 11, 0), at(5, 15, 30), 7200, eg, 900));

        sys.registerPassenger("Jana Hany", "jana@example.com", "01001234567", "A1234567");
        sys.registerPassenger("Omar Sherif", "omar@example.com", "01111234567", "");
    }

    private static LocalDateTime at(int daysFromToday, int hour, int minute) {
        return LocalDate.now().plusDays(daysFromToday).atTime(hour, minute);
    }

    private static void flight(AirlineReservationSystem sys, Flight f) throws Exception {
        Fx.addDefaultSeats(f, 2, 4, 24);
        sys.addFlight(f);
    }
}
