package airline.model;

import airline.exception.InvalidDataException;

public enum SeatClass {
    ECONOMY(1.0),
    BUSINESS(1.5),
    FIRST_CLASS(2.0);

    private final double priceMultiplier;

    SeatClass(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }

    public double getPriceMultiplier() {
        return priceMultiplier;
    }

    public static SeatClass requireValid(SeatClass seatClass) throws InvalidDataException {
        if (seatClass == null) {
            throw new InvalidDataException("Seat class cannot be null");
        }
        return seatClass;
    }
}