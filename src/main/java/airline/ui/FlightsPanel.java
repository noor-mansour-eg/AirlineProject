package airline.ui;

import airline.model.*;
import airline.service.AirlineReservationSystem;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Search, sort, manage flights and book seats. */
final class FlightsPanel extends BorderPane implements Fx.Refreshable {

    private static final String[] SORT_OPTIONS = {
            "Departure time", "Price (low to high)", "Price (high to low)", "Duration", "Airline"};

    private final AirlineReservationSystem sys;
    private final TextField from = new TextField();
    private final TextField to = new TextField();
    private final TextField date = new TextField();
    private final ComboBox<String> sortBox = new ComboBox<>(FXCollections.observableArrayList(SORT_OPTIONS));
    private final TableView<Flight> table = Fx.table(
            Fx.<Flight>col("Flight", 70, Flight::getFlightNumber),
            Fx.<Flight>col("Type", 100, Flight::getFlightType),
            Fx.<Flight>col("Airline", 110, f -> f.getAirline().getAirlineName()),
            Fx.<Flight>col("From", 90, Flight::getOrigin),
            Fx.<Flight>col("To", 90, Flight::getDestination),
            Fx.<Flight>col("Departs", 130, f -> f.getDepartureTime().format(Fx.DATE_TIME)),
            Fx.<Flight>col("Arrives", 130, f -> f.getArrivalTime().format(Fx.DATE_TIME)),
            Fx.<Flight>col("Duration", 70, f -> Fx.duration(f.getDuration())),
            Fx.<Flight>col("Price (EGP)", 90, f -> Fx.money(f.calculatePrice())),
            Fx.<Flight>col("Seats free", 80, f -> f.getAvailableSeats().size() + " / " + f.getSeats().size()));

    FlightsPanel(AirlineReservationSystem sys) {
        this.sys = sys;
        setPadding(new Insets(12));

        from.setPromptText("any");
        to.setPromptText("any");
        date.setPromptText("yyyy-mm-dd");
        from.setPrefColumnCount(9);
        to.setPrefColumnCount(9);
        date.setPrefColumnCount(8);
        sortBox.getSelectionModel().select(0);

        HBox searchBar = new HBox(8, new Label("From"), from, new Label("To"), to, new Label("Date"), date,
                new Label("Sort by"), sortBox,
                Fx.button("Search", () -> search(true)), Fx.button("Clear", this::clear));
        searchBar.setAlignment(Pos.CENTER_LEFT);
        searchBar.setPadding(new Insets(0, 0, 10, 0));
        setTop(searchBar);
        setCenter(table);

        HBox buttons = new HBox(8,
                Fx.button("Book seat…", this::bookSeat),
                Fx.button("Add flight…", this::addFlight),
                Fx.button("Change price…", this::changePrice),
                Fx.button("Reschedule…", this::reschedule),
                Fx.button("Remove", this::remove));
        buttons.setPadding(new Insets(10, 0, 0, 0));
        setBottom(buttons);

        sortBox.setOnAction(e -> search(false));
        search(false);
    }

    @Override
    public void refresh() {
        search(false);
    }

    // ------------------------------------------------------------ search and sort

    private void clear() {
        from.clear();
        to.clear();
        date.clear();
        sortBox.getSelectionModel().select(0);
        search(false);
    }

    private void search(boolean report) {
        try {
            LocalDate day = date.getText().isBlank() ? null : Fx.parseDate(date.getText(), "Date");
            List<Flight> found = sys.searchFlights(from.getText(), to.getText(), day);
            table.getItems().setAll(sorted(found));
        } catch (Exception e) {
            if (report) Fx.error(Fx.windowOf(this), e);
        }
    }

    private List<Flight> sorted(List<Flight> flights) {
        Comparator<Flight> byPrice = Comparator.comparingDouble(Flight::calculatePrice);
        switch (sortBox.getSelectionModel().getSelectedIndex()) {
            case 1:
                return sys.sortedFlights(flights, byPrice);
            case 2:
                return sys.sortedFlights(flights, byPrice.reversed());
            case 3:
                return sys.sortedFlights(flights, Comparator.comparing(Flight::getDuration));
            case 4:
                return sys.sortedFlights(flights,
                        Comparator.comparing((Flight f) -> f.getAirline().getAirlineName()));
            default:
                return sys.sortedFlights(flights);
        }
    }

    private Flight selected() {
        Flight f = table.getSelectionModel().getSelectedItem();
        if (f == null) Fx.info(Fx.windowOf(this), "Select a flight first.");
        return f;
    }

    // ------------------------------------------------------------ actions

    private void bookSeat() {
        Flight f = selected();
        if (f == null) return;
        List<Passenger> passengers = sys.getAllPassengers();
        if (passengers.isEmpty()) {
            Fx.info(Fx.windowOf(this), "Register a passenger first (Passengers tab).");
            return;
        }
        List<Seat> free = f.getAvailableSeats();
        if (free.isEmpty()) {
            Fx.info(Fx.windowOf(this), "Flight " + f.getFlightNumber() + " has no free seats.");
            return;
        }
        ComboBox<Passenger> who = new ComboBox<>(FXCollections.observableArrayList(passengers));
        Fx.display(who, p -> "#" + p.getPassengerId() + "  " + p.getFullName());
        who.getSelectionModel().select(0);
        ComboBox<Seat> seat = new ComboBox<>(FXCollections.observableArrayList(free));
        Fx.display(seat, s -> s.getSeatNumber() + "  -  " + s.getSeatClass() + "  -  "
                + Fx.money(f.calculatePrice() * s.getSeatClass().getPriceMultiplier()) + " EGP");
        seat.getSelectionModel().select(0);
        boolean ok = Fx.formDialog(Fx.windowOf(this), "Book a seat on " + f.getFlightNumber(),
                Fx.form("Passenger", who, "Seat", seat), () -> {
                    Passenger p = who.getValue();
                    Seat s = seat.getValue();
                    Booking b = sys.bookSeat(p.getPassengerId(), f.getFlightNumber(), s.getSeatNumber());
                    Fx.info(Fx.windowOf(this), "Booking #" + b.getBookingId() + " created (" + b.getStatus() + ").\n"
                            + "Total: " + Fx.money(b.getTotalPrice()) + " EGP\n"
                            + "Confirm it from the Bookings tab.");
                });
        if (ok) refresh();
    }

    private void addFlight() {
        List<Airline> airlines = sys.getAirlines();
        if (airlines.isEmpty()) {
            Fx.info(Fx.windowOf(this), "Add an airline first (Airlines tab).");
            return;
        }
        TextField number = new TextField();
        TextField origin = new TextField();
        TextField destination = new TextField();
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        TextField departure = new TextField(tomorrow.atTime(10, 0).format(Fx.DATE_TIME));
        TextField arrival = new TextField(tomorrow.atTime(12, 0).format(Fx.DATE_TIME));
        TextField price = new TextField("1000");
        TextField extra = new TextField("100");
        ComboBox<String> type = new ComboBox<>(FXCollections.observableArrayList("Domestic", "International"));
        type.getSelectionModel().select(0);
        ComboBox<Airline> airline = new ComboBox<>(FXCollections.observableArrayList(airlines));
        Fx.display(airline, a -> a.getAirlineCode() + " - " + a.getAirlineName());
        airline.getSelectionModel().select(0);
        Spinner<Integer> first = new Spinner<>(0, 50, 2);
        Spinner<Integer> business = new Spinner<>(0, 100, 4);
        Spinner<Integer> economy = new Spinner<>(0, 300, 24);
        for (Spinner<Integer> s : List.of(first, business, economy)) s.setEditable(true);

        boolean ok = Fx.formDialog(Fx.windowOf(this), "Add flight", Fx.form(
                "Flight number", number, "Type", type, "Airline", airline,
                "From", origin, "To", destination,
                "Departure (yyyy-mm-dd hh:mm)", departure, "Arrival (yyyy-mm-dd hh:mm)", arrival,
                "Base price (EGP)", price, "Service fee / int'l tax (EGP)", extra,
                "First class seats", first, "Business seats", business, "Economy seats", economy), () -> {
            LocalDateTime dep = Fx.parseDateTime(departure.getText(), "Departure");
            LocalDateTime arr = Fx.parseDateTime(arrival.getText(), "Arrival");
            double base = Fx.parseMoney(price.getText(), "Base price");
            double fee = Fx.parseMoney(extra.getText(), "Fee / tax");
            Airline a = airline.getValue();
            Flight f = type.getSelectionModel().getSelectedIndex() == 0
                    ? new DomesticFlight(number.getText(), origin.getText(), destination.getText(), dep, arr, base, a, fee)
                    : new InternationalFlight(number.getText(), origin.getText(), destination.getText(), dep, arr, base, a, fee);
            Fx.addDefaultSeats(f, first.getValue(), business.getValue(), economy.getValue());
            sys.addFlight(f);
        });
        if (ok) refresh();
    }

    private void changePrice() {
        Flight f = selected();
        if (f == null) return;
        TextField price = new TextField(String.valueOf(f.getBasePrice()));
        boolean ok = Fx.formDialog(Fx.windowOf(this), "Change base price of " + f.getFlightNumber(),
                Fx.form("New base price (EGP)", price),
                () -> sys.updateFlightBasePrice(f.getFlightNumber(), Fx.parseMoney(price.getText(), "Price")));
        if (ok) refresh();
    }

    private void reschedule() {
        Flight f = selected();
        if (f == null) return;
        TextField dep = new TextField(f.getDepartureTime().format(Fx.DATE_TIME));
        TextField arr = new TextField(f.getArrivalTime().format(Fx.DATE_TIME));
        boolean ok = Fx.formDialog(Fx.windowOf(this), "Reschedule " + f.getFlightNumber(),
                Fx.form("Departure (yyyy-mm-dd hh:mm)", dep, "Arrival (yyyy-mm-dd hh:mm)", arr),
                () -> sys.updateFlightSchedule(f.getFlightNumber(),
                        Fx.parseDateTime(dep.getText(), "Departure"), Fx.parseDateTime(arr.getText(), "Arrival")));
        if (ok) refresh();
    }

    private void remove() {
        Flight f = selected();
        if (f == null || !Fx.confirm(Fx.windowOf(this), "Remove flight " + f.getFlightNumber() + "?")) return;
        try {
            sys.removeFlight(f.getFlightNumber());
            refresh();
        } catch (Exception e) {
            Fx.error(Fx.windowOf(this), e);
        }
    }
}
