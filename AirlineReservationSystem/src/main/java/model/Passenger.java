package model;

import exception.InvalidPassengerException;

import java.util.Objects;
import java.util.regex.Pattern;


public class Passenger {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^\\+?[0-9]{7,15}$");
    private static final Pattern PASSPORT_PATTERN =
            Pattern.compile("^[A-Za-z0-9]{6,9}$");

    private final int passengerId;
    private String fullName;
    private String email;
    private String phone;
    private String passportNumber; 

    public Passenger(int passengerId, String fullName, String email, String phone, String passportNumber) throws InvalidPassengerException {
        if (passengerId <= 0) {
            throw new InvalidPassengerException("Passenger ID must be positive.");
        }
        String cleanName = validateName(fullName);
        String cleanEmail = validateEmail(email);
        String cleanPhone = validatePhone(phone);
        String cleanPassport = validatePassport(passportNumber);

        this.passengerId = passengerId;
        this.fullName = cleanName;
        this.email = cleanEmail;
        this.phone = cleanPhone;
        this.passportNumber = cleanPassport;
    }

    
    public String getPassengerDetails() {
        return "ID: " + passengerId
                + " | Name: " + fullName
                + " | Email: " + email
                + " | Phone: " + phone
                + " | Passport: " + (passportNumber == null ? "N/A" : passportNumber);
    }

   
    public void updateDetails(String fullName, String email, String phone)
            throws InvalidPassengerException {
        String cleanName = validateName(fullName);
        String cleanEmail = validateEmail(email);
        String cleanPhone = validatePhone(phone);
        this.fullName = cleanName;
        this.email = cleanEmail;
        this.phone = cleanPhone;
    }

    
    public void updatePassportNumber(String passportNumber) throws InvalidPassengerException {
        this.passportNumber = validatePassport(passportNumber);
    }

   
    public double getDiscountRate() {
        return 0.0;
    }

    public boolean hasPassport() {
        return passportNumber != null;
    }

    //  Getters 

    public int getPassengerId() { return passengerId; }
    public String getFullName() { return fullName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getPassportNumber() { return passportNumber; }

    // validation

    private static String validateName(String name) throws InvalidPassengerException {
        if (name == null || name.isBlank()) {
            throw new InvalidPassengerException("Full name must not be empty.");
        }
        return name.trim();
    }

    private static String validateEmail(String email) throws InvalidPassengerException {
        if (email == null || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new InvalidPassengerException("Invalid email address: " + email);
        }
        return email.trim();
    }

    private static String validatePhone(String phone) throws InvalidPassengerException {
        if (phone == null || !PHONE_PATTERN.matcher(phone.trim()).matches()) {
            throw new InvalidPassengerException(
                    "Invalid phone number (7-15 digits, optional leading +): " + phone);
        }
        return phone.trim();
    }

    private static String validatePassport(String passport) throws InvalidPassengerException {
        if (passport == null || passport.isBlank()) {
            return null; // optional
        }
        String clean = passport.trim().toUpperCase();
        if (!PASSPORT_PATTERN.matcher(clean).matches()) {
            throw new InvalidPassengerException(
                    "Invalid passport number (6-9 letters/digits): " + passport);
        }
        return clean;
    }

    

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger)) return false;
        return passengerId == ((Passenger) o).passengerId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(passengerId);
    }

    @Override
    public String toString() {
        return getPassengerDetails();
    }
}