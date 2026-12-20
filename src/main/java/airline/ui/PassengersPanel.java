package airline.ui;

import airline.model.Passenger;
import airline.service.AirlineReservationSystem;
import javafx.geometry.Insets;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

final class PassengersPanel extends BorderPane implements Fx.Refreshable {

    private final AirlineReservationSystem sys;
    private final TableView<Passenger> table = Fx.table(
            Fx.<Passenger>col("ID", 50, p -> String.valueOf(p.getPassengerId())),
            Fx.<Passenger>col("Full name", 200, Passenger::getFullName),
            Fx.<Passenger>col("Email", 220, Passenger::getEmail),
            Fx.<Passenger>col("Phone", 130, Passenger::getPhone),
            Fx.<Passenger>col("Passport", 110, p -> p.getPassportNumber() == null ? "" : p.getPassportNumber()));

    PassengersPanel(AirlineReservationSystem sys) {
        this.sys = sys;
        setPadding(new Insets(12));
        setCenter(table);
        HBox buttons = new HBox(8,
                Fx.button("Register passenger…", this::register),
                Fx.button("Edit details…", this::edit),
                Fx.button("Remove", this::remove));
        buttons.setPadding(new Insets(10, 0, 0, 0));
        setBottom(buttons);
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(sys.getAllPassengers());
    }

    private Passenger selected() {
        Passenger p = table.getSelectionModel().getSelectedItem();
        if (p == null) Fx.info(Fx.windowOf(this), "Select a passenger first.");
        return p;
    }

    private void register() {
        TextField name = new TextField();
        TextField email = new TextField();
        TextField phone = new TextField();
        TextField passport = new TextField();
        boolean ok = Fx.formDialog(Fx.windowOf(this), "Register passenger",
                Fx.form("Full name", name, "Email", email, "Phone (7-15 digits)", phone,
                        "Passport (optional, 6-9 chars)", passport),
                () -> sys.registerPassenger(name.getText(), email.getText(), phone.getText(), passport.getText()));
        if (ok) refresh();
    }

    private void edit() {
        Passenger p = selected();
        if (p == null) return;
        TextField name = new TextField(p.getFullName());
        TextField email = new TextField(p.getEmail());
        TextField phone = new TextField(p.getPhone());
        boolean ok = Fx.formDialog(Fx.windowOf(this), "Edit passenger #" + p.getPassengerId(),
                Fx.form("Full name", name, "Email", email, "Phone", phone),
                () -> sys.updatePassengerDetails(p.getPassengerId(), name.getText(), email.getText(), phone.getText()));
        if (ok) refresh();
    }

    private void remove() {
        Passenger p = selected();
        if (p == null || !Fx.confirm(Fx.windowOf(this), "Remove " + p.getFullName() + "?")) return;
        try {
            sys.removePassenger(p.getPassengerId());
            refresh();
        } catch (Exception e) {
            Fx.error(Fx.windowOf(this), e);
        }
    }
}
