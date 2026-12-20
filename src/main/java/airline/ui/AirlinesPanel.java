package airline.ui;

import airline.model.Airline;
import airline.service.AirlineReservationSystem;
import javafx.geometry.Insets;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

final class AirlinesPanel extends BorderPane implements Fx.Refreshable {

    private final AirlineReservationSystem sys;
    private final TableView<Airline> table = Fx.table(
            Fx.<Airline>col("Code", 120, Airline::getAirlineCode),
            Fx.<Airline>col("Name", 400, Airline::getAirlineName));

    AirlinesPanel(AirlineReservationSystem sys) {
        this.sys = sys;
        setPadding(new Insets(12));
        setCenter(table);
        HBox buttons = new HBox(8, Fx.button("Add airline…", this::addAirline));
        buttons.setPadding(new Insets(10, 0, 0, 0));
        setBottom(buttons);
        refresh();
    }

    @Override
    public void refresh() {
        table.getItems().setAll(sys.getAirlines());
    }

    private void addAirline() {
        TextField code = new TextField();
        TextField name = new TextField();
        boolean added = Fx.formDialog(Fx.windowOf(this), "Add airline",
                Fx.form("Code (e.g. MS)", code, "Name", name),
                () -> sys.addAirline(new Airline(code.getText(), name.getText())));
        if (added) refresh();
    }
}
