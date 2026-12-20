package airline.ui;

import airline.exception.InvalidDataException;
import airline.model.Flight;
import airline.model.Seat;
import airline.model.SeatClass;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;
import java.util.function.Function;

/** Small JavaFX helpers shared by all panels: dialogs, forms, tables, parsing, formatting. */
final class Fx {

    static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm");

    /** A panel that can re-read its data from the system. */
    interface Refreshable { void refresh(); }

    /** An action that may fail; failures are shown to the user in a dialog. */
    interface Task { void run() throws Exception; }

    private Fx() { }

    static Window windowOf(Node node) {
        return node == null || node.getScene() == null ? null : node.getScene().getWindow();
    }

    // ------------------------------------------------------------ dialogs

    private static Alert alert(Alert.AlertType type, Window owner, String title, String message, ButtonType... buttons) {
        Alert a = new Alert(type, message, buttons);
        a.setTitle(title);
        a.setHeaderText(null);
        a.getDialogPane().setMinHeight(Region.USE_PREF_SIZE);
        if (owner != null) {
            a.initOwner(owner);
        }
        return a;
    }

    static void error(Window owner, Throwable t) {
        String msg = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        alert(Alert.AlertType.ERROR, owner, "Error", msg, ButtonType.OK).showAndWait();
    }

    static void info(Window owner, String message) {
        alert(Alert.AlertType.INFORMATION, owner, "Airline Reservation System", message, ButtonType.OK).showAndWait();
    }

    static boolean confirm(Window owner, String message) {
        Optional<ButtonType> r = alert(Alert.AlertType.CONFIRMATION, owner, "Please confirm", message,
                ButtonType.YES, ButtonType.NO).showAndWait();
        return r.isPresent() && r.get() == ButtonType.YES;
    }

    /**
     * Shows a form with OK / Cancel. When OK is pressed the task runs; if it fails the error is shown
     * and the form stays open with what the user typed, so nothing has to be re-entered.
     *
     * @return true if the task succeeded, false if the user cancelled
     */
    static boolean formDialog(Window owner, String title, Node form, Task onOk) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        if (owner != null) {
            dialog.initOwner(owner);
        }
        dialog.getDialogPane().setContent(form);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        Button ok = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);
        ok.addEventFilter(ActionEvent.ACTION, event -> {
            try {
                onOk.run();
            } catch (Exception e) {
                error(windowOf(dialog.getDialogPane()), e);
                event.consume(); // keep the dialog open
            }
        });
        Optional<ButtonType> result = dialog.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    /** Builds a two-column form: label, node, label, node, ... */
    static GridPane form(Object... labelsAndFields) {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        grid.setPadding(new Insets(16));
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            Node field = (Node) labelsAndFields[i + 1];
            grid.add(new Label((String) labelsAndFields[i]), 0, i / 2);
            grid.add(field, 1, i / 2);
            GridPane.setHgrow(field, Priority.ALWAYS);
        }
        return grid;
    }

    // ------------------------------------------------------------ widgets

    static Button button(String text, Runnable action) {
        Button b = new Button(text);
        b.setOnAction(e -> action.run());
        return b;
    }

    static <T> TableColumn<T, String> col(String title, double width, Function<T, String> text) {
        TableColumn<T, String> c = new TableColumn<>(title);
        c.setCellValueFactory(cell -> new ReadOnlyStringWrapper(text.apply(cell.getValue())));
        c.setPrefWidth(width);
        c.setMinWidth(width);
        c.setSortable(false); // the order is controlled by the Sort-by box, not by clicking headers
        return c;
    }

    @SafeVarargs
    static <T> TableView<T> table(TableColumn<T, String>... columns) {
        TableView<T> table = new TableView<>();
        table.getColumns().addAll(columns);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPlaceholder(new Label("Nothing to show"));
        return table;
    }

    /** Shows each item of the combo box using the given text function. */
    static <T> void display(ComboBox<T> box, Function<T, String> text) {
        box.setCellFactory(list -> new ListCell<T>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : text.apply(item));
            }
        });
        box.setButtonCell(new ListCell<T>() {
            @Override protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : text.apply(item));
            }
        });
    }

    // ------------------------------------------------------------ formatting / parsing

    static String money(double value) {
        return String.format("%.2f", value);
    }

    static String duration(Duration d) {
        return d.toHours() + "h " + String.format("%02d", d.toMinutesPart()) + "m";
    }

    static LocalDateTime parseDateTime(String text, String field) throws InvalidDataException {
        try {
            return LocalDateTime.parse(text.trim(), DATE_TIME);
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(field + " must look like 2026-12-25 18:30");
        }
    }

    static LocalDate parseDate(String text, String field) throws InvalidDataException {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new InvalidDataException(field + " must look like 2026-12-25");
        }
    }

    static double parseMoney(String text, String field) throws InvalidDataException {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new InvalidDataException(field + " must be a number");
        }
    }

    // ------------------------------------------------------------ seats

    /** Adds F1.. (first class), B1.. (business) and E1.. (economy) seats to a flight. */
    static void addDefaultSeats(Flight flight, int first, int business, int economy)
            throws InvalidDataException {
        for (int i = 1; i <= first; i++) flight.addSeat(new Seat("F" + i, SeatClass.FIRST_CLASS));
        for (int i = 1; i <= business; i++) flight.addSeat(new Seat("B" + i, SeatClass.BUSINESS));
        for (int i = 1; i <= economy; i++) flight.addSeat(new Seat("E" + i, SeatClass.ECONOMY));
    }
}
