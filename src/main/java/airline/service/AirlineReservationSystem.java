package airline.service;

import airline.model.*;
import airline.exception.*;
import java.time.*;
import java.util.*;

public class AirlineReservationSystem {
    private final AirlineManager airlineManager = new AirlineManager();
    private final FlightManager flightManager = new FlightManager();
    private final PassengerManager passengerManager = new PassengerManager();
    private final BookingManager bookingManager = new BookingManager();
    private final SearchManager searchManager = new SearchManager(flightManager);
    private final Clock clock;

    public AirlineReservationSystem() { this(Clock.systemDefaultZone()); }
    public AirlineReservationSystem(Clock clock) { this.clock = Objects.requireNonNull(clock); }
    private void ensureNotDeparted(Flight f) throws OperationNotAllowedException {
        if (f.getDepartureTime().isBefore(LocalDateTime.now(clock)))
            throw new OperationNotAllowedException("Flight has departed");
    }
    public void addAirline(Airline a) throws InvalidDataException { airlineManager.addAirline(a); }
    public Airline findAirline(String code) throws AirlineNotFoundException { return airlineManager.findAirline(code); }
    public List<Airline> getAirlines() { return airlineManager.getAirlines(); }
    public void addFlight(Flight f) throws InvalidDataException, AirlineNotFoundException {
        if (f == null) throw new InvalidDataException("Flight is required");
        airlineManager.findAirline(f.getAirline().getAirlineCode());
        flightManager.addFlight(f);
    }
    public Flight findFlight(String no) throws FlightNotFoundException { return flightManager.findFlight(no); }
    public List<Flight> getFlights() { return flightManager.getFlights(); }
    public void updateFlightSchedule(String no, LocalDateTime dep, LocalDateTime arr)
            throws FlightNotFoundException, InvalidDataException, OperationNotAllowedException {
        ensureNotDeparted(findFlight(no));
        if (dep == null || !dep.isAfter(LocalDateTime.now(clock)))
            throw new InvalidDataException("New departure must be in the future");
        flightManager.updateSchedule(no, dep, arr);
    }
    public void updateFlightBasePrice(String no, double price)
            throws FlightNotFoundException, InvalidDataException, OperationNotAllowedException {
        ensureNotDeparted(findFlight(no));
        flightManager.updateBasePrice(no, price);
    }
    public void removeFlight(String no) throws FlightNotFoundException, OperationNotAllowedException {
        Flight f = findFlight(no);
        if (bookingManager.hasActiveBookingsForFlight(f.getFlightNumber()))
            throw new OperationNotAllowedException("Flight has active bookings");
        flightManager.removeFlight(f.getFlightNumber());
    }
    public List<Flight> searchFlights(String from, String to, LocalDate date) {
        return searchManager.searchFlights(from, to, date);
    }
    public List<Flight> sortedFlights(List<Flight> flights) { return searchManager.sortedFlights(flights); }
    public List<Flight> sortedFlights(List<Flight> flights, Comparator<Flight> cmp) {
        return searchManager.sortedFlights(flights, cmp);
    }
    public Passenger registerPassenger(String name, String email, String phone, String passport)
            throws InvalidPassengerException { return passengerManager.registerPassenger(name, email, phone, passport); }
    public Passenger findPassenger(int id) throws PassengerNotFoundException { return passengerManager.findPassenger(id); }
    public void updatePassengerDetails(int id, String name, String email, String phone)
            throws PassengerNotFoundException, InvalidPassengerException {
        passengerManager.updatePassengerDetails(id, name, email, phone);
    }
    public List<Passenger> getAllPassengers() { return passengerManager.getAllPassengers(); }
    public void removePassenger(int id) throws PassengerNotFoundException, OperationNotAllowedException {
        findPassenger(id);
        if (bookingManager.hasActiveBookingsForPassenger(id))
            throw new OperationNotAllowedException("Passenger has active bookings");
        passengerManager.removePassenger(id);
    }
    public Booking bookSeat(int passengerId, String flightNo, String seatNo)
            throws PassengerNotFoundException, FlightNotFoundException, SeatNotFoundException,
            InvalidDataException, InvalidPassengerException, SeatUnavailableException, OperationNotAllowedException {
        Passenger p = findPassenger(passengerId);
        Flight f = findFlight(flightNo);
        ensureNotDeparted(f);
        return bookingManager.createBooking(p, f, f.findSeat(seatNo));
    }
    public void confirmBooking(int bookingId) throws BookingNotFoundException,
            InvalidBookingStateException, OperationNotAllowedException {
        ensureNotDeparted(findBooking(bookingId).getFlight());
        bookingManager.confirmBooking(bookingId);
    }
    public void cancelBooking(int bookingId) throws BookingNotFoundException,
            InvalidBookingStateException, OperationNotAllowedException {
        Booking b = findBooking(bookingId);
        if (b.getStatus() == BookingStatus.CONFIRMED) ensureNotDeparted(b.getFlight());
        bookingManager.cancelBooking(bookingId);
    }
    public Booking findBooking(int bookingId) throws BookingNotFoundException { return bookingManager.findBooking(bookingId); }
    public List<Booking> getPassengerBookings(int passengerId) throws PassengerNotFoundException {
        findPassenger(passengerId);
        return bookingManager.getPassengerBookings(passengerId);
    }
}
