package java_project;

import java_project.Employee.Employee;
import java_project.Flight.Flight;
import java_project.Flight.Seat;
import java_project.FlightAttendant.FlightAttendant;
import java_project.Passenger.Passenger;

import java.util.ArrayList;

import java_project.Pilot.Pilot;

import java_project.Utils.*;
import javafx.beans.value.ObservableValue;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Callback;
import javafx.scene.control.TableColumn.CellDataFeatures;
import javafx.beans.property.SimpleObjectProperty;

public class MyApplication
{
    private StackPane contentArea;

    public void start(Stage primaryStage)
    {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("main-layout");

        // Our beautiful sidebar...
        VBox sidebar = new VBox(20);
        sidebar.getStyleClass().add("sidebar");
        sidebar.setPrefWidth(260);

        Label titleLabel = new Label(Constants.PROJECT_NAME);
        titleLabel.getStyleClass().add("sidebar-title");
        sidebar.getChildren().add(titleLabel);

        // Dropdown Accordion
        Accordion accordion = new Accordion();

        // Flight Submenu
        TitledPane paneFlights = createFlightsPane();

        // People Submenu
        TitledPane panePeople = createPeoplePane();

        accordion.getPanes().addAll(paneFlights, panePeople);
        sidebar.getChildren().add(accordion);

        // Reports button
        Button reportsButton = createSubButton("View Airport Reports");
        reportsButton.setOnAction(e -> {
            showReportsListView();
        });
        sidebar.getChildren().add(reportsButton);

        // Content Area
        contentArea = new StackPane();
        contentArea.getStyleClass().add("content-area");
        showWelcomeView();

        mainLayout.setLeft(sidebar);
        mainLayout.setCenter(contentArea);

        Scene scene = new Scene(mainLayout, 1050, 700);
        scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());

        primaryStage.setTitle(Constants.PROJECT_NAME);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private TitledPane createFlightsPane()
    {
        VBox flightsMenu = new VBox(8);
        flightsMenu.setPadding(new Insets(10));

        Button btnAddFlight = createSubButton("Add Flight");
        Button btnShowFlights = createSubButton("Show Flights");

        btnAddFlight.setOnAction(e -> showFlightForm(null));
        btnShowFlights.setOnAction(e -> showFlightsListView());

        flightsMenu.getChildren().addAll(btnAddFlight, btnShowFlights);

        TitledPane paneFlights = new TitledPane("Manage Flights", flightsMenu);
        paneFlights.getStyleClass().add("sidebar-pane");

        return paneFlights;
    }

    private TitledPane createPeoplePane()
    {
        VBox peopleMenu = new VBox(8);
        peopleMenu.setPadding(new Insets(10));

        Button btnAddPerson = createSubButton("Add Person");
        Button btnShowPeople = createSubButton("Show People");

        btnAddPerson.setOnAction(e -> showPersonForm(null));
        btnShowPeople.setOnAction(e -> showPeopleTabsView());

        peopleMenu.getChildren().addAll(btnAddPerson, btnShowPeople);

        TitledPane panePeople = new TitledPane("Manage People", peopleMenu);
        panePeople.getStyleClass().add("sidebar-pane");

        return panePeople;
    }

    private Button createSubButton(String btnTitle)
    {
        Button btn = new Button(btnTitle);
        btn.getStyleClass().add("sidebar-btn");
        return btn;
    }

    private Button createActionButton(String btnTitle)
    {
        Button btn = new Button(btnTitle);
        btn.getStyleClass().add("action-btn");
        return btn;
    }

    private void showWelcomeView() {
        VBox view = new VBox(15);
        view.setAlignment(Pos.CENTER);

        Label lbl = new Label("Welcome to Airport System Control Panel");
        lbl.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #2d3748;");

        Label subLbl = new Label("Please choose what you want to do from sidebar on your left.");
        subLbl.setStyle("-fx-font-size: 14px; -fx-text-fill: #718096;");

        view.getChildren().addAll(lbl, subLbl);

        contentArea.getChildren().setAll(view);
    }

    private TextField addTextBox(
            Pane container, // Changed from GridPane to Pane
            String labelText,
            boolean disableInput,
            String defaultText,
            int labelColumn, int labelRow,
            int inputColumn, int inputRow) 
    {
        Label formLabel = new Label(labelText);
        TextField textField = new TextField();
        
        if (defaultText != null && !defaultText.isEmpty())
            textField.setText(defaultText);

        textField.setDisable(disableInput);

        // If the container is a gridpane, then specify its row and input.
        if (container instanceof GridPane)
        {
            GridPane grid = (GridPane)container;
            grid.add(formLabel, labelColumn, labelRow);
            grid.add(textField, inputColumn, inputRow);
        } 
        else if (container instanceof HBox || container instanceof VBox)
        {
            // Just directly add them to the HBox/VBox container without caring about anything else
            container.getChildren().addAll(formLabel, textField);
        } 
        else
        {
            // Don't accept any other type!
            throw new IllegalArgumentException("Unsupported layout type: " + container.getClass().getName());
        }

        return textField;
    }

    private ComboBox<String> addSelectBox(
            Pane container,
            String labelText,
            boolean disableInput,
            String defaultText,
            String[] options,
            int labelColumn, int labelRow,
            int inputColumn, int inputRow) 
    {
        Label formLabel = new Label(labelText);

        ComboBox<String> comboBox = new ComboBox<>();
        if (options != null && options.length > 0)
            comboBox.getItems().addAll(java.util.Arrays.asList(options));

        if (defaultText != null && !defaultText.isEmpty())
            comboBox.setValue(defaultText);

        comboBox.setDisable(disableInput);

        // If the container is a gridpane, then specify its row and input.
        if (container instanceof GridPane)
        {
            GridPane grid = (GridPane)container;
            grid.add(formLabel, labelColumn, labelRow);
            grid.add(comboBox, inputColumn, inputRow);
        } 
        else if (container instanceof HBox || container instanceof VBox)
        {
            // Just directly add them to the HBox/VBox container without caring about anything else
            container.getChildren().addAll(formLabel, comboBox);
        } 
        else
        {
            // Don't accept any other type!
            throw new IllegalArgumentException("Unsupported layout type: " + container.getClass().getName());
        }

        return comboBox;
    }

    private void showFlightForm(Flight flightToEdit)
    {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("view-container");
        grid.setHgap(15);
        grid.setVgap(15);

        Label header = new Label(flightToEdit != null ? "Edit this Flight" : "Add a new Flight");
        header.getStyleClass().add("view-header");
        GridPane.setColumnSpan(header, 2);

        grid.add(header, 0, 0);

        TextField destinationInput = addTextBox(
            grid,
            "Destination:",
            false,
            flightToEdit != null ? String.valueOf(flightToEdit.getDestination()) : "",
            0, 1,
            1, 1
        );

        TextField seatsInput = addTextBox(
            grid,
            "Max Capacity Seats:",
            flightToEdit != null,
            flightToEdit != null ? String.valueOf(flightToEdit.getMaxSeats()) : "",
            0, 2,
            1, 2
        );

        // For the ID display
        addTextBox(
            grid,
            "Flight ID:",
            true,
            flightToEdit != null ? String.valueOf(flightToEdit.getId()) : "ID is generated automatically.",
            0, 3,
            1, 3
        );

        String[] availableStates = flightToEdit != null ? flightToEdit.getAvailableStates() : Flight.states;
        boolean disableStateBox = availableStates == null || availableStates.length == 1;
        ComboBox<String> stateBox = addSelectBox(
            grid,
            "Flight State:",
            disableStateBox,
            flightToEdit != null ? flightToEdit.getStateStr() : "Scheduled",
            availableStates,
            0, 4,
            1, 4
        );

        ComboBox<String> pilotsBox = addSelectBox(
            grid,
            "Assigned Pilot",
            flightToEdit != null && (flightToEdit.isFlightCancelled() || !flightToEdit.getStateStr().equals("Scheduled")),
            flightToEdit != null && flightToEdit.getPilot() != null ? Manager.getPersonStr(flightToEdit.getPilot()) : "Not Assigned",
            Manager.getAllPeopleShortened(Constants.ClassType.CLASS_PILOT, true),
            0, 5,
            1, 5
        );

        ComboBox<String> flightAttendantBox = addSelectBox(
            grid,
            "Assigned Flight Attendant",
            flightToEdit != null && flightToEdit.isFlightCancelled(),
            flightToEdit != null && flightToEdit.getFlightAttendant() != null ? Manager.getPersonStr(flightToEdit.getFlightAttendant()) : "Not Assigned",
            Manager.getAllPeopleShortened(Constants.ClassType.CLASS_FLIGHTATTENDANT, true),
            0, 6,
            1, 6
        );

        HBox controlBox = new HBox(12);
        {
            Button btnSave = createActionButton("Save Flight");
            controlBox.getChildren().add(btnSave);

            btnSave.setOnAction(e -> {
                try
                {
                    String destination = destinationInput.getText().trim();
                    int seats = seatsInput.getText().trim().isEmpty() ? -1 : Integer.parseInt(seatsInput.getText());

                    if (destination.isEmpty() || seats == -1)
                        throw new IllegalArgumentException("Destination and Max Seats Capacity cannot be empty!");

                    if (flightToEdit != null)
                    {
                        flightToEdit.setDestination(destination);
                        flightToEdit.setState(stateBox.getValue());
                        flightToEdit.setPilot((Pilot)Manager.getPersonFromStr(pilotsBox.getValue(), Constants.ClassType.CLASS_PILOT));
                        flightToEdit.setFlightAttendant((FlightAttendant)Manager.getPersonFromStr(flightAttendantBox.getValue(), Constants.ClassType.CLASS_FLIGHTATTENDANT));
                    }
                    else
                    {
                        Flight flight = new Flight(destination, seats);
                        flight.setState(stateBox.getValue());
                        flight.setPilot((Pilot)Manager.getPersonFromStr(pilotsBox.getValue(), Constants.ClassType.CLASS_PILOT));
                        flight.setFlightAttendant((FlightAttendant)Manager.getPersonFromStr(flightAttendantBox.getValue(), Constants.ClassType.CLASS_FLIGHTATTENDANT));
                        Manager.addFlight(flight);
                    }

                    showFlightsListView();
                }
                catch (NumberFormatException ex)
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);

                    alert.setTitle("Data Format Error");
                    alert.setHeaderText("Invalid Numeric Format Detected");
                    alert.setContentText("Please ensure ID fields, Salary, Hours, and Seat Arrays numbers contain numbers only.");

                    alert.showAndWait();
                }
                catch (IllegalArgumentException ex)
                {
                    Alert alert = new Alert(Alert.AlertType.WARNING);

                    alert.setTitle("Validation Warning");
                    alert.setHeaderText("Missing Form Properties");

                    alert.setContentText(ex.getMessage());
        
                    alert.showAndWait();
                }
                catch (Exception ex)
                {
                    Alert alert = new Alert(Alert.AlertType.ERROR);

                    alert.setTitle("Application Execution Error");
                    alert.setHeaderText("An unexpected internal backend error occurred");
                    alert.setContentText("Details: " + ex.toString());

                    ex.printStackTrace();
        
                    alert.showAndWait();
                }
            });

            if (flightToEdit != null)
            {
                Button btnDelete = createActionButton("Delete Flight");
                controlBox.getChildren().add(btnDelete);

                btnDelete.setOnAction(e -> {
                    Manager.removeFlight(flightToEdit);
                    showFlightsListView();
                });
            }
        }

        grid.add(controlBox, 1, 7);

        contentArea.getChildren().setAll(grid);
    }

    private class MyColumn<S, T>
    {
        private final String title;
        private final Callback<CellDataFeatures<S, T>, ObservableValue<T>> cellValueFactory;
        private final int prefWidth;

        public MyColumn(String title, Callback<CellDataFeatures<S, T>, ObservableValue<T>> cellValueFactory, int prefWidth)
        {
            this.title = title;
            this.cellValueFactory = cellValueFactory;
            this.prefWidth = prefWidth;
        }

        public String getTitle()
        { 
            return title;
        }

        public Callback<CellDataFeatures<S, T>, ObservableValue<T>> getCellValueFactory()
        {
            return cellValueFactory;
        }

        public int getPrefWidth()
        {
            return prefWidth;
        }
    }

    private void autoFitColumns(TableView<?> tableView)
    {
        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        
        for (TableColumn<?, ?> fxColumn : tableView.getColumns())
        {
            double maxTextLength = fxColumn.getText().length();
            
            for (Object item : tableView.getItems())
            {
                if (fxColumn.getCellValueFactory() != null)
                {
                    try
                    {
                        @SuppressWarnings({ "rawtypes", "unchecked" })
                        var cellDataFeatures = new TableColumn.CellDataFeatures(tableView, fxColumn, item);

                        @SuppressWarnings("unchecked")
                        var observableValue = fxColumn.getCellValueFactory().call(cellDataFeatures);
                        if (observableValue != null && observableValue.getValue() != null)
                        {
                            String cellText = String.valueOf(observableValue.getValue());
                            if (cellText.length() > maxTextLength)
                            {
                                maxTextLength = cellText.length();
                            }
                        }
                    }
                    catch (Exception ignored)
                    {
                    }
                }
            }

            double calculatedWidth = (maxTextLength * 8.0) + 35;
            fxColumn.setMinWidth(calculatedWidth);
            fxColumn.setPrefWidth(calculatedWidth);
        }
    }

    @SafeVarargs
    private <S> void buildTableView(
        TableView<S> tableView,
        String placeHolderLabelStr,
        MyColumn<S, ?>... columns)
    {
        Label placeHolderLabel = new Label(placeHolderLabelStr);
        placeHolderLabel.getStyleClass().add("list-placeholder");
        tableView.setPlaceholder(placeHolderLabel);

        tableView.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);

        for (MyColumn<S, ?> column : columns)
        {
            TableColumn<S, Object> fxColumn = new TableColumn<>(column.getTitle());

            @SuppressWarnings("rawtypes")
            Callback factory = (Callback)column.getCellValueFactory();

            fxColumn.setCellValueFactory(factory);

            tableView.getColumns().add(fxColumn);

            fxColumn.setMinWidth(column.getPrefWidth());
            fxColumn.setPrefWidth(column.getPrefWidth());
        }
    }

    private void showFlightsListView()
    {
        VBox view = new VBox(15);
        view.getStyleClass().add("view-container");

        Label header = new Label("Current Flights");
        header.getStyleClass().add("view-header");

        TableView<Flight> tableView = new TableView<>();
        buildTableView(
            tableView,
            "No flight was added yet",
            new MyColumn<Flight, Integer>(
                "Flight ID",
                data -> new SimpleObjectProperty<>(data.getValue().getId()),
                120
            ),
            new MyColumn<Flight, String>(
                "Destination",
                data -> new SimpleObjectProperty<>(data.getValue().getDestination()),
                250
            ),
            new MyColumn<Flight, String>(
                "Reserved Seats",
                data -> new SimpleObjectProperty<>(data.getValue().getReservedSeatsCount() + " / " + data.getValue().getMaxSeats()),
                180
            ),
            new MyColumn<Flight, String>(
                "Status State",
                data -> new SimpleObjectProperty<>(data.getValue().getStateStr()),
                180
            ),
            new MyColumn<Flight, String>(
                "Assigned Pilot",
                data -> {
                    String assignedPilotStr = "";
                    Pilot assignedPilot = data.getValue().getPilot();
                    if (assignedPilot == null)
                        assignedPilotStr = "Not Assigned";
                    else
                        assignedPilotStr = Manager.getPersonStr(assignedPilot);

                    return new SimpleObjectProperty<>(assignedPilotStr);
                },
                180
            ),
            new MyColumn<Flight, String>(
                "Assigned Flight Attendant",
                data -> {
                    String assignedFlightAttendantStr = "";
                    FlightAttendant assignedFlightAttendant = data.getValue().getFlightAttendant();
                    if (assignedFlightAttendant == null)
                        assignedFlightAttendantStr = "Not Assigned";
                    else
                        assignedFlightAttendantStr = Manager.getPersonStr(assignedFlightAttendant);

                    return new SimpleObjectProperty<>(assignedFlightAttendantStr);
                },
                180
            )
        );

        for (int i = 0; i < Manager.getFlightsCount(); i++)
            tableView.getItems().add(Manager.getFlight(i));

        Button btnEdit = createActionButton("Edit Flight");
        btnEdit.setOnAction(e -> {
            Flight targetFlight = tableView.getSelectionModel().getSelectedItem();
            if (targetFlight != null)
                showFlightForm(targetFlight);
        });

        VBox.setVgrow(tableView, Priority.ALWAYS);
        view.getChildren().addAll(header, tableView, btnEdit);
        contentArea.getChildren().setAll(view);
    }

    private void showPersonForm(Person personToEdit)
    {
        // Main container holding the grid and the action button
        VBox mainFormContainer = new VBox(20);
        mainFormContainer.getStyleClass().add("view-container");

        Label header = new Label(personToEdit == null ? "Add a Person" : "Edit this Person");
        header.getStyleClass().add("view-header");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);

        ComboBox<String> personType = addSelectBox(
            grid,
            "Person Type:",
            false,
            "Normal Person",
            new String[]{"Normal Person", "Employee", "Passenger"},
            0, 0,
            1, 0
        );

        TextField nameText = addTextBox(
            grid,
            "Name:",
            false,
            "",
            0, 1,
            1, 1
        );

        TextField idText = addTextBox(
            grid,
            "ID Number:",
            false,
            "",
            0, 2,
            1, 2
        );

        TextField nationalityText = addTextBox(
            grid,
            "Nationality:",
            false,
            "",
            0, 3,
            1, 3
        );

        // The main VBox that contains all the other person type inputs.
        VBox structuralFrame = new VBox(10);
        GridPane.setColumnSpan(structuralFrame, 2);

        // Employee Inputs
        VBox employeeBaseBox = new VBox(10);
        VBox pilotBaseBox = new VBox(10);
        VBox flightAttendantBaseBox = new VBox(10);
        ArrayList<Control> inputsList = new ArrayList<>();
        ComboBox<String> empTitle;
        {
            // Normal Employee (Standard for all types of employees)
            addTextBox(
                employeeBaseBox,
                "Salary:",
                false,
                null,
                0, 0, 0, 0 // All are 0 because this is just a VBox
            );

            addSelectBox(
                employeeBaseBox,
                "Shift:",
                false,
                "Morning",
                new String[]{"Morning", "Evening", "Night"},
                0, 0, 0, 0
            );

            empTitle = addSelectBox(
                employeeBaseBox,
                "Job Title:",
                false,
                "Just a Normal Employee",
                new String[]{"Just a Normal Employee", "Pilot", "Flight Attendant"},
                0, 0, 0, 0
            );

            // Pilot Employee
            addTextBox(
                pilotBaseBox,
                "Fly Hours:",
                false,
                null,
                0, 0, 0, 0
            );

            addTextBox(
                pilotBaseBox,
                "Certificates (comma-separated):",
                false,
                null,
                0, 0, 0, 0
            );

            addTextBox(
                pilotBaseBox,
                "Licenses (comma-separated):",
                false,
                null,
                0, 0, 0, 0
            );

            // Flights Box
            addSelectBox(
                pilotBaseBox,
                "Assigned Flight",
                false,
                "Not Assigned",
                Manager.getAllFlightsShortened(true),
                0, 0, 0, 0
            );

            // FlightAttendant Inputs
            addTextBox(
                flightAttendantBaseBox,
                "Total Attended Flights:",
                false,
                null,
                0, 0, 0, 0
            );

            addTextBox(
                flightAttendantBaseBox,
                "Languages (comma-separated):",
                false,
                null,
                0, 0, 0, 0
            );

            // Flights Box
            addSelectBox(
                flightAttendantBaseBox,
                "Assigned Flight",
                false,
                "Not Assigned",
                Manager.getAllFlightsShortened(true),
                0, 0, 0, 0
            );

            empTitle.setOnAction(e -> {
                inputsList.clear();
                employeeBaseBox.getChildren().removeAll(pilotBaseBox, flightAttendantBaseBox);
                ObservableList<Node> typeNodes = null;
                for (Node node : employeeBaseBox.getChildren())
                {
                    if (node instanceof TextField || node instanceof ComboBox)
                    {
                        inputsList.add((Control)node);
                    }
                }

                if (empTitle.getValue().equals("Pilot"))
                {
                    employeeBaseBox.getChildren().add(pilotBaseBox);
                    typeNodes = pilotBaseBox.getChildren();
                }
                else if (empTitle.getValue().equals("Flight Attendant"))
                {
                    employeeBaseBox.getChildren().add(flightAttendantBaseBox);
                    typeNodes = flightAttendantBaseBox.getChildren();
                }

                if (typeNodes != null)
                {
                    for (Node node : typeNodes)
                    {
                        if (node instanceof TextField || node instanceof ComboBox)
                        {
                            inputsList.add((Control)node);
                        }
                    }
                }
            });
        }

        // Passenger Inputs
        VBox passengerBaseBox = new VBox(10);
        {
            addTextBox(
                passengerBaseBox,
                "Passport ID:",
                false,
                null,
                0, 0, 0, 0
            );

            addTextBox(
                passengerBaseBox,
                "Passport End Date:",
                false,
                null,
                0, 0, 0, 0
            );

            ComboBox<String> passengerFlights = addSelectBox(
                passengerBaseBox,
                "Assigned Flight:",
                false,
                "Not Assigned",
                Manager.getAllFlightsShortened(true),
                0, 0, 0, 0
            );

            ComboBox<String> passengerSeats = addSelectBox(
                passengerBaseBox,
                "Flight Seat:",
                true,
                "",
                new String[]{""},
                0, 0, 0, 0
            );

            passengerFlights.setOnAction(e -> {
                passengerSeats.getItems().clear();
                String value = passengerFlights.getValue();
                passengerSeats.setVisible(false);
                passengerSeats.setManaged(false);
                passengerSeats.setDisable(true);
    
                if (!value.equals("Not Assigned"))
                {                    
                    Flight flight = Manager.getFlightFromStr(value);
                    if (flight != null)
                    {
                        passengerSeats.setVisible(true);
                        passengerSeats.setManaged(true);
                        passengerSeats.setDisable(false);

                        for (int i = 0; i < flight.getMaxSeats(); i++)
                        {
                            Seat seat = flight.getSeatAtIndex(i);
                            if (seat != null && !seat.isAvailable())
                                continue;

                            passengerSeats.getItems().add(String.valueOf(i));
                        }
                    }
                }

                if (!passengerSeats.getItems().isEmpty())
                    passengerSeats.getSelectionModel().selectFirst();
            });
        }

        // Person Type Action Handler
        personType.setOnAction(e -> {
            inputsList.clear();
            empTitle.setValue("Just a Normal Employee");

            ObservableList<Node> typeNodes = null;

            structuralFrame.getChildren().clear();
            if (personType.getValue().equals("Employee"))
            {
                structuralFrame.getChildren().add(employeeBaseBox);
                typeNodes = employeeBaseBox.getChildren();
            }
            else if (personType.getValue().equals("Passenger"))
            {
                structuralFrame.getChildren().add(passengerBaseBox);
                typeNodes = passengerBaseBox.getChildren();
            }

            if (typeNodes != null)
            {
                for (Node node : typeNodes)
                {
                    if (node instanceof TextField || node instanceof ComboBox)
                    {
                        inputsList.add((Control)node);
                    }
                }
            }
        });

        grid.add(structuralFrame, 0, 4);

        // ScrollPane (To not make the grid take more height for nothing)
        ScrollPane formScrollPane = new ScrollPane(grid);
        formScrollPane.getStyleClass().add("form-scroll-pane");
        formScrollPane.setFitToWidth(true);
        VBox.setVgrow(formScrollPane, Priority.ALWAYS);

        Button btnSave = createActionButton("Save Person");

        Button btnDelete = null;
        if (personToEdit != null)
        {
            btnDelete = createActionButton("Delete Person");
            btnDelete.setOnAction(e -> {
                Manager.removePerson(personToEdit);
                showPeopleTabsView();
            });
        }

        if (personToEdit != null)
        {
            nameText.setText(personToEdit.getName());

            idText.setText(String.valueOf(personToEdit.getPersonId()));
            idText.setDisable(true);

            nationalityText.setText(personToEdit.getNationality());

            String personTypeStr = "Normal Person";
            if (personToEdit.isEmployed())
            {
                personTypeStr = "Employee";
            }
            else if (personToEdit.isPassenger())
            {
                personTypeStr = "Passenger";
            }

            personType.setValue(personTypeStr);
            personType.setDisable(true);

            if (personToEdit.isEmployed())
            {
                Employee emp = (Employee)personToEdit;

                String empTitleStr = "Just a Normal Employee";
                if (emp.isPilot())
                {
                    empTitleStr = "Pilot";
                }
                else if (emp.isFlightAttendant())
                {
                    empTitleStr = "Flight Attendant";
                }

                structuralFrame.getChildren().clear();
                structuralFrame.getChildren().add(employeeBaseBox);

                employeeBaseBox.getChildren().removeAll(pilotBaseBox, flightAttendantBaseBox);
                if (emp.isPilot())
                {
                    employeeBaseBox.getChildren().add(pilotBaseBox);
                }
                else if (emp.isFlightAttendant())
                {
                    employeeBaseBox.getChildren().add(flightAttendantBaseBox);
                }

                empTitle.setValue(empTitleStr);
                empTitle.setDisable(true);

                inputsList.clear();
                for (Node node : employeeBaseBox.getChildren())
                {
                    if (node instanceof TextField || node instanceof ComboBox)
                    {
                        inputsList.add((Control)node);
                    }
                }
                if (emp.isPilot())
                {
                    for (Node node : pilotBaseBox.getChildren())
                    {
                        if (node instanceof TextField || node instanceof ComboBox)
                        {
                            inputsList.add((Control)node);
                        }
                    }
                }
                else if (emp.isFlightAttendant())
                {
                    for (Node node : flightAttendantBaseBox.getChildren())
                    {
                        if (node instanceof TextField || node instanceof ComboBox)
                        {
                            inputsList.add((Control)node);
                        }
                    }
                }

                TextField salaryField = (TextField)inputsList.get(0);
                salaryField.setText(String.valueOf(emp.getSalary()));

                @SuppressWarnings("unchecked")
                ComboBox<String> shiftField = (ComboBox<String>)inputsList.get(1);
                shiftField.setValue(emp.getShift());

                if (emp.isPilot())
                {
                    Pilot pilot = (Pilot)emp;
                    TextField flyHoursField = (TextField)inputsList.get(3);
                    flyHoursField.setText(String.valueOf(pilot.getFlyHours()));

                    TextField certificatesField = (TextField)inputsList.get(4);
                    certificatesField.setText(pilot.getCertificates());

                    TextField licensesField = (TextField)inputsList.get(5);
                    licensesField.setText(pilot.getLicenses());

                    @SuppressWarnings("unchecked")
                    ComboBox<String> flightsBox = (ComboBox<String>)inputsList.get(6);
                    if (pilot.getFlight() == null)
                        flightsBox.setValue("Not Assigned");
                    else
                        flightsBox.setValue(Manager.getFlightStr(pilot.getFlight()));
                }
                else if (emp.isFlightAttendant())
                {
                    FlightAttendant flightAttendant = (FlightAttendant)emp;
                    TextField flightsCountField = (TextField)inputsList.get(3);
                    flightsCountField.setText(String.valueOf(flightAttendant.getFlightsCount()));

                    TextField languagesField = (TextField)inputsList.get(4);
                    languagesField.setText(flightAttendant.getLanguages());

                    @SuppressWarnings("unchecked")
                    ComboBox<String> flightsBox = (ComboBox<String>)inputsList.get(5);
                    if (flightAttendant.getFlight() == null)
                        flightsBox.setValue("Not Assigned");
                    else
                        flightsBox.setValue(Manager.getFlightStr(flightAttendant.getFlight()));
                }
            }
            else if (personToEdit.isPassenger())
            {
                structuralFrame.getChildren().clear();
                structuralFrame.getChildren().add(passengerBaseBox);

                inputsList.clear();
                for (Node node : passengerBaseBox.getChildren())
                {
                    if (node instanceof TextField || node instanceof ComboBox)
                    {
                        inputsList.add((Control)node);
                    }
                }

                Passenger passenger = (Passenger)personToEdit;
                TextField passportIdField = (TextField)inputsList.get(0);
                passportIdField.setText(String.valueOf(passenger.getPassportId()));
                passportIdField.setDisable(true);

                TextField passportEndDateField = (TextField)inputsList.get(1);
                passportEndDateField.setText(passenger.getPassportEndDate());
                passportEndDateField.setDisable(true);

                @SuppressWarnings("unchecked")
                ComboBox<String> flightsBoxField = (ComboBox<String>)inputsList.get(2);
                if (passenger.getFlight() != null)
                {
                    flightsBoxField.setValue(Manager.getFlightStr(passenger.getFlight()));
                }

                @SuppressWarnings("unchecked")
                ComboBox<String> flightSeatField = (ComboBox<String>)inputsList.get(3);
                flightSeatField.setValue(String.valueOf(passenger.getSeatId()));
            }
        }

        btnSave.setOnAction(e -> {
            try
            {
                String name = nameText.getText().trim();
                String nationality = nationalityText.getText().trim();
                String type = personType.getValue();
                int id = idText.getText().trim().isEmpty() ? -1 : Integer.parseInt(idText.getText().trim());

                // Validate base fields
                if (name.isEmpty() || id == -1 || nationality.isEmpty())
                    throw new IllegalArgumentException("Base person fields (Name, ID, Nationality) cannot be blank.");

                if (personToEdit != null)
                {
                    personToEdit.setName(name);
                    personToEdit.setNationality(nationality);
                }

                if (type.equals("Normal Person"))
                {
                    if (personToEdit == null)
                        Manager.addPerson(new Person(name, id, nationality));

                    showPeopleTabsView();
                    return;
                }

                if (type.equals("Employee"))
                {
                    /*
                     * Supposedly inputs for Employee:
                     * 0 = Salary
                     * 1 = Shift
                     * 2 = Title
                     */
                    if (inputsList.size() < 3)
                        throw new Exception("Unexpected error occured");

                    TextField salaryText = (TextField)inputsList.get(0);
                    int salary = salaryText.getText().trim().isEmpty() ? -1 : Integer.parseInt(salaryText.getText().trim());
                    if (salary == -1)
                        throw new IllegalArgumentException("Salary field cannot be empty.");

                    @SuppressWarnings("unchecked")
                    ComboBox<String> shiftBox = (ComboBox<String>)inputsList.get(1);

                    String shift = shiftBox.getValue();
                    String title = empTitle.getValue();

                    Employee empToEdit = null;
                    if (personToEdit != null)
                    {
                        empToEdit = (Employee)personToEdit;
                        empToEdit.setSalary(salary);
                        empToEdit.setShift(shift);
                    }

                    if (title.equals("Pilot"))
                    {
                        /*
                         * 3 = Fly Hours
                         * 4 = Certificates
                         * 5 = Licenses
                         * 6 = Assigned Flight
                         */
                        if (inputsList.size() < 7)
                            throw new Exception("Unexpected error occured");

                        TextField flyHoursField = (TextField)inputsList.get(3);

                        int flyHours = flyHoursField.getText().trim().isEmpty() ? -1 : Integer.parseInt(flyHoursField.getText().trim());
                        if (flyHours == -1)
                            throw new IllegalArgumentException("Fly hours field cannot be empty.");

                        TextField certificatesField = (TextField)inputsList.get(4);
                        String[] certificates = certificatesField.getText().isEmpty() ? new String[0] : certificatesField.getText().split(",\\s*");

                        TextField licensesField = (TextField)inputsList.get(5);
                        String[] licenses = licensesField.getText().isEmpty() ? new String[0] : licensesField.getText().split(",\\s*");

                        @SuppressWarnings("unchecked")
                        ComboBox<String> flightsBox = (ComboBox<String>)inputsList.get(6);
                        String flightId = flightsBox.getValue();

                        Flight assignedFlight = null;
                        if (!flightId.equals("Not Assigned"))
                            assignedFlight = Manager.getFlightFromStr(flightId);

                        Pilot pilot;
                        if (empToEdit != null)
                        {
                            pilot = (Pilot)empToEdit;
                            pilot.setFlyHours(flyHours);
                            pilot.setCertificates(certificates);
                            pilot.setLicenses(licenses);
                            pilot.setFlight(assignedFlight);
                        }
                        else
                        {
                            pilot = new Pilot(name, id, nationality, salary, shift, flyHours, certificates, licenses);
                            pilot.setFlight(assignedFlight);
                            Manager.addPerson(pilot);
                        }

                        showPeopleTabsView();
                        return;
                    }
                    else if (title.equals("Flight Attendant"))
                    {
                        /*
                         * 3 = Flights Count
                         * 4 = Languages
                         * 5 = Assigned Flight
                         */
                        if (inputsList.size() < 6)
                            throw new Exception("Unexpected error occured");

                        TextField flightsCounTextField = (TextField)inputsList.get(3);

                        int flightsCount = flightsCounTextField.getText().trim().isEmpty() ? -1 : Integer.parseInt(flightsCounTextField.getText().trim());
                        if (flightsCount == -1)
                            throw new IllegalArgumentException("Flghts count field cannot be empty.");

                        TextField languagesField = (TextField)inputsList.get(4);
                        String[] languages = languagesField.getText().isEmpty() ? new String[0] : languagesField.getText().split(",\\s*");

                        @SuppressWarnings("unchecked")
                        ComboBox<String> flightsBox = (ComboBox<String>)inputsList.get(5);
                        String flightId = flightsBox.getValue();

                        Flight assignedFlight = null;
                        if (!flightId.equals("Not Assigned"))
                            assignedFlight = Manager.getFlightFromStr(flightId);

                        FlightAttendant flightAttendant;
                        if (empToEdit != null)
                        {
                            flightAttendant = (FlightAttendant)empToEdit;
                            flightAttendant.setFlightsCount(flightsCount);
                            flightAttendant.setLanguages(languages);
                            flightAttendant.setFlight(assignedFlight);
                        }
                        else
                        {
                            flightAttendant = new FlightAttendant(name, id, nationality, salary, shift, flightsCount, languages);
                            flightAttendant.setFlight(assignedFlight);
                            Manager.addPerson(flightAttendant);
                        }

                        showPeopleTabsView();
                        return;
                    }

                    if (empToEdit == null)
                        Manager.addPerson(new Employee(name, id, nationality, salary, shift));

                    showPeopleTabsView();
                    return;
                }

                if (type.equals("Passenger"))
                {
                    /*
                     * Supposedly inputs for Passenger:
                     * 0 = Passport ID
                     * 1 = Passport End Date
                     * 2 = Flight
                     * 3 = Flight Seat
                     */
                    if (inputsList.size() < 4)
                        throw new Exception("Unexpected error occured");

                    TextField passportIdText = (TextField)inputsList.get(0);
                    int passportId = passportIdText.getText().trim().isEmpty() ? -1 : Integer.parseInt(passportIdText.getText().trim());
                    if (passportId == -1)
                        throw new IllegalArgumentException("Passport ID field cannot be empty.");

                    TextField passportEndDateText = (TextField)inputsList.get(1);
                    String passportEndDate = passportEndDateText.getText().trim();
                    if (passportEndDate.isEmpty())
                        throw new IllegalArgumentException("Passport End Date field cannot be empty.");

                    @SuppressWarnings("unchecked")
                    ComboBox<String> flightsBox = (ComboBox<String>)inputsList.get(2);

                    String selectedFlightStr = flightsBox.getValue();
                    Flight flight = null;
                    Passenger passenger = null;
                    if (personToEdit == null)
                        passenger = new Passenger(name, id, nationality, passportId, passportEndDate, "Unknown");
                    else
                        passenger = (Passenger)personToEdit;

                    if (!selectedFlightStr.equals("Not Assigned"))
                    {
                        flight = Manager.getFlightFromStr(selectedFlightStr);

                        @SuppressWarnings("unchecked")
                        ComboBox<String> seatBox = (ComboBox<String>)inputsList.get(3);

                        int seatIndex = Integer.parseInt(seatBox.getValue());
                        passenger.setFlight(flight);
                        try
                        {
                            flight.reserveSeat(passenger, seatIndex);
                            passenger.setDestination(flight.getDestination());
                        }
                        catch (Exception s)
                        {
                            System.err.println(s.getMessage());
                        }
                    }

                    if (personToEdit == null)
                        Manager.addPerson(passenger);

                    showPeopleTabsView();
                    return;
                }
            }
            catch (NumberFormatException ex)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);

                alert.setTitle("Data Format Error");
                alert.setHeaderText("Invalid Numeric Format Detected");
                alert.setContentText("Please ensure ID fields, Salary, Hours, and Seat Arrays numbers contain numbers only.");

                alert.showAndWait();
            }
            catch (IllegalArgumentException ex)
            {
                Alert alert = new Alert(Alert.AlertType.WARNING);

                alert.setTitle("Validation Warning");
                alert.setHeaderText("Missing Form Properties");

                alert.setContentText(ex.getMessage());
    
                alert.showAndWait();
            }
            catch (Exception ex)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);

                alert.setTitle("Application Execution Error");
                alert.setHeaderText("An unexpected internal backend error occurred");
                alert.setContentText("Details: " + ex.toString());

                ex.printStackTrace(); // Still prints full trace to IDE terminal console log
    
                alert.showAndWait();
            }
        });

        mainFormContainer.getChildren().addAll(header, formScrollPane, btnSave);
        if (personToEdit != null)
        {
            mainFormContainer.getChildren().add(btnDelete);
        }

        contentArea.getChildren().setAll(mainFormContainer);
    }

    private void showPeopleTabsView()
    {
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        tabPane.getTabs().add(new Tab("Normal People", createTabularPeopleList("Normal Person", Constants.ClassType.CLASS_NORMAL_PERSON)));
        tabPane.getTabs().add(new Tab("Normal Employees", createTabularPeopleList("Normal Employees", Constants.ClassType.CLASS_EMPLOYEE)));
        tabPane.getTabs().add(new Tab("Pilots", createTabularPeopleList("Pilot", Constants.ClassType.CLASS_PILOT)));
        tabPane.getTabs().add(new Tab("Flight Attendants", createTabularPeopleList("FlightAttendant", Constants.ClassType.CLASS_FLIGHTATTENDANT)));
        tabPane.getTabs().add(new Tab("Passengers", createTabularPeopleList("Passenger", Constants.ClassType.CLASS_PASSENGER)));

        VBox view = new VBox(15, tabPane);
        view.getStyleClass().add("view-container");
        contentArea.getChildren().setAll(view);
    }

    private VBox createTabularPeopleList(String categoryFilter, Constants.ClassType classType)
    {
        VBox layoutBox = new VBox(10);
        layoutBox.setPadding(new Insets(10, 0, 0, 0));

        TableView<Person> tableView = new TableView<>();
        
        String placeholderText = "No " + categoryFilter.toLowerCase() + " added yet.";

        // Exists in all tables
        buildTableView(
            tableView,
            placeholderText,
            new MyColumn<Person, String>(
                "Person ID",
                data -> new SimpleObjectProperty<>(String.valueOf(data.getValue().getPersonId())),
                120
            ),
            new MyColumn<Person, String>(
                "Name",
                data -> new SimpleObjectProperty<>(data.getValue().getName()),
                120
            ),
            new MyColumn<Person, String>(
                "ID Number",
                data -> new SimpleObjectProperty<>(String.valueOf(data.getValue().getId())),
                60
            ),
            new MyColumn<Person, String>(
                "Nationality",
                data -> new SimpleObjectProperty<>(data.getValue().getNationality()),
                70
            )
        );
    
        switch (classType)
        {
        case Constants.ClassType.CLASS_EMPLOYEE:
        case Constants.ClassType.CLASS_PILOT:
        case Constants.ClassType.CLASS_FLIGHTATTENDANT:
            {
                buildTableView(
                    tableView,
                    placeholderText,
                    new MyColumn<Person, String>(
                        "Salary",
                        data -> {
                            Employee emp = (Employee)data.getValue();
                            return new SimpleObjectProperty<>(String.valueOf(emp.getSalary()));
                        },
                        60
                    ),
                    new MyColumn<Person, String>(
                        "Shift",
                        data -> {
                            Employee emp = (Employee)data.getValue();
                            return new SimpleObjectProperty<>(emp.getShift());
                        },
                        60
                    )
                );

                if (classType == Constants.ClassType.CLASS_PILOT)
                {
                    buildTableView(
                        tableView,
                        placeholderText,
                        new MyColumn<Person, String>(
                            "Fly Hours",
                            data -> {
                                Pilot pilot = (Pilot)data.getValue();
                                return new SimpleObjectProperty<>(String.valueOf(pilot.getFlyHours()));
                            },
                            60
                        ),
                        new MyColumn<Person, String>(
                            "Certificates",
                            data -> {
                                Pilot pilot = (Pilot)data.getValue();
                                return new SimpleObjectProperty<>(pilot.getCertificates());
                            },
                            140
                        ),
                        new MyColumn<Person, String>(
                            "Licenses",
                            data -> {
                                Pilot pilot = (Pilot)data.getValue();
                                return new SimpleObjectProperty<>(pilot.getLicenses());
                            },
                            120
                        ),
                        new MyColumn<Person, String>(
                            "Assigned Flight",
                            data -> {
                                Pilot pilot = (Pilot)data.getValue();
                                String flightStr = pilot.getFlight() == null ? "Not Assigned" :
                                                    Manager.getFlightStr(pilot.getFlight());
                                return new SimpleObjectProperty<>(flightStr);
                            },
                            130
                        )
                    );

                    // Add pilots:
                    for (int i = 0; i < Manager.getPilotsCount(); i++)
                    {
                        Pilot pilot = Manager.getPilot(i);
                        tableView.getItems().add(pilot);
                    }
                }
                else if (classType == Constants.ClassType.CLASS_FLIGHTATTENDANT)
                {
                    buildTableView(
                        tableView,
                        placeholderText,
                        new MyColumn<Person, String>(
                            "Flights Count",
                            data -> {
                                FlightAttendant flightAttendant = (FlightAttendant)data.getValue();
                                return new SimpleObjectProperty<>(String.valueOf(flightAttendant.getFlightsCount()));
                            },
                            80
                        ),
                        new MyColumn<Person, String>(
                            "Languages",
                            data -> {
                                FlightAttendant flightAttendant = (FlightAttendant)data.getValue();
                                return new SimpleObjectProperty<>(flightAttendant.getLanguages());
                            },
                            130
                        ),
                        new MyColumn<Person, String>(
                            "Assigned Flight",
                            data -> {
                                FlightAttendant flightAttendant = (FlightAttendant)data.getValue();
                                String flightStr = flightAttendant.getFlight() == null ? "Not Assigned" :
                                                    Manager.getFlightStr(flightAttendant.getFlight());
                                return new SimpleObjectProperty<>(flightStr);
                            },
                            130
                        )
                    );

                    // Add Flight Attendants:
                    for (int i = 0; i < Manager.getFlightAttendantsCount(); i++)
                    {
                        FlightAttendant flightAttendant = Manager.getFlightAttendant(i);
                        tableView.getItems().add(flightAttendant);
                    }
                }
                else
                {
                    // Add normal employees:
                    for (int i = 0; i < Manager.getEmployeesCount(); i++)
                    {
                        Employee emp = Manager.getEmployee(i);
                        tableView.getItems().add(emp);
                    }
                }

                break;
            }

        case Constants.ClassType.CLASS_PASSENGER:
            {
                buildTableView(
                    tableView,
                    placeholderText,
                    new MyColumn<Person, String>(
                        "Passport ID",
                        data -> {
                            Passenger passenger = (Passenger)data.getValue();
                            return new SimpleObjectProperty<>(String.valueOf(passenger.getPassportId()));
                        },
                        85
                    ),
                    new MyColumn<Person, String>(
                        "Passport End Date",
                        data -> {
                            Passenger passenger = (Passenger)data.getValue();
                            return new SimpleObjectProperty<>(passenger.getPassportEndDate());
                        },
                        100
                    ),
                    new MyColumn<Person, String>(
                        "Destination",
                        data -> {
                            Passenger passenger = (Passenger)data.getValue();
                            return new SimpleObjectProperty<>(passenger.getDestination());
                        },
                        110
                    )
                );

                // Add passengers:
                for (int i = 0; i < Manager.getPassengersCount(); i++)
                {
                    Passenger passenger = Manager.getPassenger(i);
                    tableView.getItems().add(passenger);
                }

                break;
            }

        default:
            {
                // Add normal people:
                for (int i = 0; i < Manager.getNormalPeopleCount(); i++)
                {
                    Person person = Manager.getNormalPerson(i);
                    tableView.getItems().add(person);
                }

                break;
            }    
        }

        autoFitColumns(tableView);

        Button btnEdit = createActionButton("Edit " + categoryFilter);
        btnEdit.getStyleClass().add("action-btn");
        btnEdit.setOnAction(e -> {
            Person targetPerson = tableView.getSelectionModel().getSelectedItem();
            if (targetPerson != null)
                showPersonForm(targetPerson);
        });

        VBox.setVgrow(tableView, Priority.ALWAYS);
        layoutBox.getChildren().addAll(tableView, btnEdit);
        return layoutBox;
    }

    private void showReportsListView()
    {
        VBox view = new VBox(15);
        view.getStyleClass().add("view-container");

        Label header = new Label("Current Reports");
        header.getStyleClass().add("view-header");

        TableView<ReportGenerator.ReportInfo> tableView = new TableView<>();
        buildTableView(
            tableView,
            "There is no report, generate one now!",
            new MyColumn<ReportGenerator.ReportInfo, String>(
                "Date",
                data -> new SimpleObjectProperty<>(data.getValue().getDate()),
                120
            ),
            new MyColumn<ReportGenerator.ReportInfo, Integer>(
                "Passengers Count",
                data -> new SimpleObjectProperty<>(data.getValue().getPassengersCount()),
                250
            ),
            new MyColumn<ReportGenerator.ReportInfo, Integer>(
                "Flights Count",
                data -> new SimpleObjectProperty<>(data.getValue().getFlightsCount()),
                180
            )
        );

        view.getChildren().addAll(header, tableView);
        HBox actionButtonsBox = new HBox(10);

        ReportGenerator.ReportInfo[] reports = Manager.getCurrentReports();
        if (reports != null)
        {
            for (ReportGenerator.ReportInfo report : reports)
                tableView.getItems().add(report);

            Button btnEdit = createActionButton("Show More Info");
            btnEdit.setOnAction(e -> {
                ReportGenerator.ReportInfo targetReport = tableView.getSelectionModel().getSelectedItem();
                if (targetReport != null)
                    showReportInfo(targetReport);
            });

            actionButtonsBox.getChildren().add(btnEdit);

            Button btnDelete = createActionButton("Delete Report");
            btnDelete.setOnAction(e -> {
                ReportGenerator.ReportInfo targetReport = tableView.getSelectionModel().getSelectedItem();
                if (targetReport != null)
                {
                    Manager.deleteReport(targetReport);
                    showReportsListView();
                }
            });

            actionButtonsBox.getChildren().add(btnDelete);
        }

        Button generateBtn = createActionButton("Generate Today's Report");
        generateBtn.setOnAction(e -> {
            try
            {
                if (!Manager.generateTodayReport())
                    return;

                showReportsListView();
            }
            catch (Exception exception)
            {
                Alert alert = new Alert(Alert.AlertType.ERROR);

                alert.setTitle("Error while trying to generate report");
                alert.setHeaderText("Duplicate Reports in a Day detected");
                alert.setContentText(exception.getMessage());

                alert.showAndWait();
            }
        });

        actionButtonsBox.getChildren().add(generateBtn);

        view.getChildren().add(actionButtonsBox);

        VBox.setVgrow(tableView, Priority.ALWAYS);
        contentArea.getChildren().setAll(view);
    }

    private void showReportInfo(ReportGenerator.ReportInfo reportInfo)
    {
        String content = Manager.getReportText(reportInfo);

        TextArea textArea = new TextArea(content);
        textArea.setEditable(false);
        textArea.setFont(Font.font("Courier New", 13));
        VBox.setVgrow(textArea, Priority.ALWAYS);

        Button closeButton = createActionButton("Close Report");

        textArea.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null)
            {
                Node textNode = textArea.lookup(".text");
                if (textNode != null)
                    textNode.setStyle("-fx-fill: #ffffff !important;"); 
            }
        });

        VBox reportContainer = new VBox(15, textArea, closeButton);
        reportContainer.setPadding(new Insets(20));
        reportContainer.setAlignment(Pos.CENTER);
        reportContainer.setStyle("-fx-background-color: #0b0c10;");

        closeButton.setOnAction(e -> {
            showReportsListView();
        });

        contentArea.getChildren().setAll(reportContainer);
    }
};
