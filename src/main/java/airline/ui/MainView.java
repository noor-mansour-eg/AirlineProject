
package airline.ui;

import airline.service.AirlineReservationSystem;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

/**
 * Main window content: one tab per area of the system,
 * plus a File menu for loading sample data.
 */
public class MainView extends BorderPane {

    private final TabPane tabs = new TabPane();
    private AirlineReservationSystem sys;

    public MainView(AirlineReservationSystem sys) {
        setTop(menuBar());
        setCenter(tabs);

        tabs.getSelectionModel().selectedItemProperty().addListener(
                (obs, old, tab) -> {
                    if (tab != null && tab.getContent() instanceof Fx.Refreshable r) {
                        r.refresh();
                    }
                }
        );

        show(sys);
    }

    /** Rebuilds every tab on top of the given system. */
    private void show(AirlineReservationSystem newSystem) {
        this.sys = newSystem;

        int selected = Math.max(
                tabs.getSelectionModel().getSelectedIndex(), 0
        );

        tabs.getTabs().setAll(
                tab("Flights", new FlightsPanel(sys)),
                tab("Airlines", new AirlinesPanel(sys)),
                tab("Passengers", new PassengersPanel(sys)),
                tab("Bookings", new BookingsPanel(sys))
        );

        tabs.getSelectionModel().select(selected);
    }

    private static Tab tab(String title, javafx.scene.Node content) {
        Tab t = new Tab(title, content);
        t.setClosable(false);
        return t;
    }

    private MenuBar menuBar() {
        Menu file = new Menu("File");

        file.getItems().add(
                item("Load sample data", this::loadSample)
        );

        return new MenuBar(file);
    }

    private static MenuItem item(String text, Runnable action) {
        MenuItem i = new MenuItem(text);
        i.setOnAction(e -> action.run());
        return i;
    }

    private javafx.stage.Window window() {
        return Fx.windowOf(this);
    }

    private void loadSample() {
        if (!Fx.confirm(
                window(),
                "Replace the current data with the sample data?"
        )) {
            return;
        }

        try {
            AirlineReservationSystem fresh =
                    new AirlineReservationSystem();

            SampleData.fill(fresh);
            show(fresh);

        } catch (Exception e) {
            Fx.error(window(), e);
        }
    }
}

