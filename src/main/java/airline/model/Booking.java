package airline.model;

import airline.exception.InvalidBookingStateException;
import airline.exception.InvalidDataException;
import airline.exception.SeatUnavailableException;
import java.time.LocalDate;

public class Booking implements PriceCalculable {
    private final int bookingId;
    private final LocalDate bookingDate;
    private final Passenger passenger;
    private final Flight flight;
    private final Seat seat;
    private final double totalPrice;
    private BookingStatus status;

    public Booking(int bookingId, Passenger passenger, Flight flight, Seat seat)
            throws SeatUnavailableException, InvalidDataException {
        if (passenger == null) {
            throw new InvalidDataException("Passenger cannot be null");
        }
        if (flight == null) {
            throw new InvalidDataException("Flight cannot be null");
        }
        if (seat == null) {
            throw new InvalidDataException("Seat cannot be null");
        }

        seat.reserve();
        this.bookingId = bookingId;
        this.bookingDate = LocalDate.now();
        this.passenger = passenger;
        this.flight = flight;
        this.seat = seat;
        this.totalPrice = flight.calculatePrice() * seat.getSeatClass().getPriceMultiplier();
        this.status = BookingStatus.PENDING;
    }

    public int getBookingId() {
        return bookingId;
    }

    public LocalDate getBookingDate() {
        return bookingDate;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Flight getFlight() {
        return flight;
    }

    public Seat getSeat() {
        return seat;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public double getTotalPrice() {
        return totalPrice;
    }

    @Override
    public double calculatePrice() {
        return totalPrice;
    }

    public boolean isActive() {
        return status != BookingStatus.CANCELLED;
    }

    public void confirm() throws InvalidBookingStateException {
        if (status != BookingStatus.PENDING) {
            throw new InvalidBookingStateException(
                    "Cannot confirm booking " + bookingId + " from state " + status);
        }
        status = BookingStatus.CONFIRMED;
    }

    public void cancel() throws InvalidBookingStateException {
        if (status == BookingStatus.CANCELLED) {
            throw new InvalidBookingStateException("Booking " + bookingId + " is already cancelled");
        }
        status = BookingStatus.CANCELLED;
        seat.release();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking other)) return false;
        return bookingId == other.bookingId;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(bookingId);
    }
}