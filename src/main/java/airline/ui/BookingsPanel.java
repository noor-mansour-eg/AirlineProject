package airline.ui;

import airline.model.Booking;
import airline.model.Passenger;
import airline.service.AirlineReservationSystem;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** View, confirm and cancel bookings (per passenger or for everyone). */
final class BookingsPanel extends BorderPane implements Fx.Refreshable {

    private static final String ALL = "All passengers";

    private final AirlineReservationSystem sys;
    private final ComboBox<Object> who = new ComboBox<>();
    private final TableView<Booking> table = Fx.table(
            Fx.<Booking>col("Booking", 60, b -> String.valueOf(b.getBookingId())),
            Fx.<Booking>col("Date", 90, b -> b.getBookingDate().toString()),
            Fx.<Booking>col("Passenger", 140, b -> b.getPassenger().getFullName()),
            Fx.<Booking>col("Flight", 70, b -> b.getFlight().getFlightNumber()),
            Fx.<Booking>col("Route", 170, b -> b.getFlight().getOrigin() + " -> " + b.getFlight().getDestination()),
            Fx.<Booking>col("Seat", 50, b -> b.getSeat().getSeatNumber()),
            Fx.<Booking>col("Class", 100, b -> b.getSeat().getSeatClass().toString()),
            Fx.<Booking>col("Status", 100, b -> b.getStatus().toString()),
            Fx.<Booking>col("Total (EGP)", 90, b -> Fx.money(b.getTotalPrice())));
    private boolean updating;

    BookingsPanel(AirlineReservationSystem sys) {
        this.sys = sys;
        setPadding(new Insets(12));
        Fx.display(who, o -> o instanceof Passenger p ? "#" + p.getPassengerId() + "  " + p.getFullName() : String.valueOf(o));
        who.setOnAction(e -> {
            if (!updating) loadBookings();
        });

        HBox top = new HBox(8, new Label("Show bookings of"), who);
        top.setAlignment(Pos.CENTER_LEFT);
        top.setPadding(new Insets(0, 0, 10, 0));
        setTop(top);
        setCenter(table);

        HBox buttons = new HBox(8,
                Fx.button("Confirm booking", this::confirmSelected),
                Fx.button("Cancel booking", this::cancelSelected));
        buttons.setPadding(new Insets(10, 0, 0, 0));
        setBottom(buttons);
        refresh();
    }

    @Override
    public void refresh() {
        Object previous = who.getValue();
        int previousId = previous instanceof Passenger p ? p.getPassengerId() : -1;
        List<Object> choices = new ArrayList<>();
        choices.add(ALL);
        Object toSelect = ALL;
        for (Passenger p : sys.getAllPassengers()) {
            choices.add(p);
            if (p.getPassengerId() == previousId) toSelect = p;
        }
        updating = true;
        who.setItems(FXCollections.observableArrayList(choices));
        who.setValue(toSelect);
        updating = false;
        loadBookings();
    }

    private void loadBookings() {
        List<Booking> shown = new ArrayList<>();
        try {
            Object choice = who.getValue();
            if (choice instanceof Passenger p) {
                shown.addAll(sys.getPassengerBookings(p.getPassengerId()));
            } else {
                for (Passenger p : sys.getAllPassengers()) {
                    shown.addAll(sys.getPassengerBookings(p.getPassengerId()));
                }
            }
        } catch (Exception e) {
            Fx.error(Fx.windowOf(this), e);
        }
        shown.sort(Comparator.comparingInt(Booking::getBookingId));
        table.getItems().setAll(shown);
    }

    private Booking selected() {
        Booking b = table.getSelectionModel().getSelectedItem();
        if (b == null) Fx.info(Fx.windowOf(this), "Select a booking first.");
        return b;
    }

    private void confirmSelected() {
        Booking b = selected();
        if (b == null) return;
        try {
            sys.confirmBooking(b.getBookingId());
            loadBookings();
        } catch (Exception e) {
            Fx.error(Fx.windowOf(this), e);
        }
    }

    private void cancelSelected() {
        Booking b = selected();
        if (b == null || !Fx.confirm(Fx.windowOf(this), "Cancel booking #" + b.getBookingId() + "?")) return;
        try {
            sys.cancelBooking(b.getBookingId());
            loadBookings();
        } catch (Exception e) {
            Fx.error(Fx.windowOf(this), e);
        }
    }
}
