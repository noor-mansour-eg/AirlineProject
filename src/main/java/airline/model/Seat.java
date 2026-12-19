package airline.model;

import airline.exception.InvalidDataException;
import airline.exception.SeatUnavailableException;

public class Seat {
    private final String seatNumber;
    private final SeatClass seatClass;
    private boolean available = true;
    Flight owner; // package-private; set when added to a Flight

    public Seat(String seatNumber, SeatClass seatClass) throws InvalidDataException {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new InvalidDataException("Seat number cannot be blank");
        }
        if (seatClass == null) {
            throw new InvalidDataException("Seat class cannot be null");
        }
        this.seatNumber = seatNumber.trim();
        this.seatClass = seatClass;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public SeatClass getSeatClass() {
        return seatClass;
    }

    public boolean isAvailable() {
        return available;
    }

    void reserve() throws SeatUnavailableException {
        if (!available) {
            throw new SeatUnavailableException("Seat " + seatNumber + " is already reserved");
        }
        this.available = false;
    }

    void release() {
        this.available = true;
    }
}