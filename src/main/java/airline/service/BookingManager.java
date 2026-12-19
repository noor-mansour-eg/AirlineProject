package airline.service;

import airline.exception.BookingNotFoundException;
import airline.exception.InvalidBookingStateException;
import airline.exception.InvalidDataException;
import airline.exception.InvalidPassengerException;
import airline.exception.SeatNotFoundException;
import airline.exception.SeatUnavailableException;
import airline.model.Booking;
import airline.model.Flight;
import airline.model.Passenger;
import airline.model.Seat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class BookingManager {
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int nextId = 1;

    public Booking createBooking(Passenger passenger, Flight flight, Seat seat)
            throws SeatUnavailableException, InvalidPassengerException,
                   InvalidDataException, SeatNotFoundException {
        if (passenger == null || flight == null || seat == null) {
            throw new InvalidDataException("Passenger, flight, and seat must not be null");
        }

        flight.validatePassenger(passenger);

        Seat flightSeat = flight.findSeat(seat.getSeatNumber());
        if (flightSeat != seat) {
            throw new SeatNotFoundException(
                    "Seat " + seat.getSeatNumber() + " does not belong to flight " + flight.getFlightNumber());
        }

        int id = nextId++;
Booking booking = new Booking(id, passenger, flight, seat);
bookings.put(id, booking);
return booking;
    }

    public void confirmBooking(int bookingId)
            throws BookingNotFoundException, InvalidBookingStateException {
        findBooking(bookingId).confirm();
    }

    public void cancelBooking(int bookingId)
            throws BookingNotFoundException, InvalidBookingStateException {
        findBooking(bookingId).cancel();
    }

    public Booking findBooking(int bookingId) throws BookingNotFoundException {
        Booking booking = bookings.get(bookingId);
        if (booking == null) {
            throw new BookingNotFoundException("Booking not found: " + bookingId);
        }
        return booking;
    }

    public List<Booking> getPassengerBookings(int passengerId) {
        List<Booking> result = new ArrayList<>();
        for (Booking booking : bookings.values()) {
            if (booking.getPassenger().getPassengerId() == passengerId) {
                result.add(booking);
            }
        }
        return Collections.unmodifiableList(result);
    }

    public boolean hasActiveBookingsForFlight(String flightNo) {
        if (flightNo == null) return false;
        for (Booking booking : bookings.values()) {
            if (booking.isActive()
                    && flightNo.equals(booking.getFlight().getFlightNumber())) {
                return true;
            }
        }
        return false;
    }

    public boolean hasActiveBookingsForPassenger(int passengerId) {
        for (Booking booking : bookings.values()) {
            if (booking.isActive()
                    && booking.getPassenger().getPassengerId() == passengerId) {
                return true;
            }
        }
        return false;
    }
}