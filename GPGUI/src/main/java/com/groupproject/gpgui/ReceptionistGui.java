package com.groupproject.gpgui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

import javax.print.Doc;
import java.io.IOException;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;


public class ReceptionistGui extends Application {

    private final ReceptionistDatabase db = new ReceptionistDatabase(); // call to create table
    private final Receptionist receptionist = new Receptionist(db);

    //Patient page
    Scene scene;
    TextField Patient_name = new TextField();
    TextField Patient_phone = new TextField();
    TextField Patient_email = new TextField();
    TextField Patient_address = new TextField();
    TextField Doctor_name = new TextField();
    TextField Patient_ID = new TextField();


    private final Label requiredLabel = new Label();
    private final Label resultLabel = new Label();

    Button add = new Button("Add New Patient");//add patient
    Button update = new Button("Update Patient");//update patient info
    Button view= new Button ("View Patient"); //View patient stats
    Button search = new Button ("Search Patient");
    Button exit = new Button("Exit");

    //Doctor page
    private final TextField Doctors_ID = new TextField();
    private final TextField Doctors_FN = new TextField();
    private final TextField Doctors_LN = new TextField();
    private final ComboBox<Specialty> docSpecialty = new ComboBox<>();
    private final TableView<DoctorRow> docTable = new TableView<>();

    //check Doc Availability
    private final ComboBox<Doctor> availDoc = new ComboBox<>();
    private final DatePicker availDate = new DatePicker();
    private final ComboBox<LocalTime> availStart = new ComboBox<>();
    private final ListView<String> avilList = new ListView<>();
    private final ListView<String> availStatus = new ListView<>();

    //display row for doctor table
    public record DoctorRow(int id, String name, String specialities){}

   Button D_exit = new Button("Exit");


    //Appointment page
    private final TextField ApptPatientID = new TextField();
    private final TextField ApptDoctorID  = new TextField();
    private final DatePicker ApptDate     = new DatePicker();
    private final ComboBox<LocalTime> ApptSlot = new ComboBox<>(FXCollections.observableArrayList());
    private final TextField ApptCancelID  = new TextField();
    private final ComboBox<String> ApptFilter = new ComboBox<>(FXCollections.observableArrayList( "All", "Booked", "Cancelled"));
    private final TableView<AppointmentRow>ApptTable = new TableView<>();

    //Display only row so the table can show readable date/time
    public record AppointmentRow(int Id, int patientID, String when, String status) {}
    public final Label ApptStatus = new Label();

    //Patient handlers
    private void handleAdd(){
        //read the fields
        //returns user input as a string with whitespaces removed
        String name = Patient_name.getText().trim();
        String phone = Patient_phone.getText().trim();
        String email = Patient_email.getText().trim();
        String address = Patient_address.getText().trim();
        String doctor = Doctor_name.getText().trim();



        //Validating name and phone entry
        //check to see if name and phone field are empty, if so send text requiring it
        if(name.isEmpty()|| phone.isEmpty()){
            requiredLabel.setText("Name and phone are required");
            return;

        }

        //calls Reciptionist.addPatient inside a task
        Task<Integer> task = new Task<Integer>() {
            @Override protected Integer call(){
                return receptionist.registerPatient(
                        name, phone, email, address, doctor);
            }
        };

        //Patients are successfully added , we clear the boxes for the next one
        task.setOnSucceeded(e ->{
            requiredLabel.setText("Patient added. ID: " + task.getValue());
            Patient_name.clear();
            Patient_phone.clear();
            Patient_email.clear();
            Patient_ID.clear();
            Patient_address.clear();
            Doctor_name.clear();
        });

        task.setOnFailed(e->{
            requiredLabel.setText("Error" + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        //run the task
        new Thread(task).start();
    }

    private void handleSearch(){

        String ID = Patient_ID.getText().trim();

        //Validating ID entry
        //check to see if name and phone field are empty, if so send text requiring it
        if(ID.isEmpty()){
            requiredLabel.setText(" ID is required");
            return;

        }

        //validate ID is a number
        int number_ID;
        try {
            number_ID = Integer.parseInt(ID);
        } catch (NumberFormatException e) {
            requiredLabel.setText("ID must be a number.");
            return;
        }

        //calls Receptionist.searchPatient inside a task
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                receptionist.searchPatient(number_ID);
                return null;
            }
        };

        task.setOnSucceeded(e ->{
            requiredLabel.setText("Patient found.");
            Patient_ID.clear();
        });

        task.setOnFailed(e->{
            requiredLabel.setText("Error" + task.getException().getMessage());
            task.getException().printStackTrace();
        });

        new Thread(task).start();

    }

    private void handleUpdate(){

        //read the fields
        //returns user input as a string with whitespaces removed
        String name = Patient_name.getText().trim();
        String ID = Patient_ID.getText().trim();
        String phone = Patient_phone.getText().trim();
        String email = Patient_email.getText().trim();
        String address = Patient_address.getText().trim();
        String doctor = Doctor_name.getText().trim();


        //identify patient by ID, then we can update information
        if(ID.isEmpty()) {
            requiredLabel.setText("ID is required");
            return;
        }

        //validate ID is a number
        int number_ID;
        try {
            number_ID = Integer.parseInt(ID);
        } catch (NumberFormatException e) {
            requiredLabel.setText("ID must be a number.");
            return;
        }

        //calls Receptionist.updatePatient inside a task
        Task<Void> task = new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                receptionist.updatePatient(number_ID, name, phone, email, address, doctor);
                return null;
            }
        };

        //Patients are successfully added , we clear the boxes for the next one
        task.setOnSucceeded(e ->{
            requiredLabel.setText("Patient updated.");
            Patient_name.clear();
            Patient_phone.clear();
            Patient_email.clear();
            Patient_address.clear();
            Doctor_name.clear();
        });

        task.setOnFailed(e->{
            requiredLabel.setText("Error" + task.getException().getMessage());
            task.getException().printStackTrace();
        });


        new Thread(task).start();

    }
    //Doctor Handlers

    private void refreshSpecialties() {
        Task<List<Specialty>> task = new Task<>() {
            @Override protected List<Specialty> call() {
                return receptionist.getSpecialties();
            }
        };
        task.setOnSucceeded(e -> docSpecialty.getItems().setAll(task.getValue()));
        task.setOnFailed(e -> availStatus.getItems().setAll(
                "Error: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    private void refreshDoctors() {
        Task<List<Doctor>> task = new Task<>() {
            @Override protected List<Doctor> call() {
                return receptionist.getDoctors();
            }
        };
        task.setOnSucceeded(e -> {
            List<Doctor> doctors = task.getValue();

            // table rows
            docTable.getItems().clear();
            for (Doctor d : doctors) {
                String specs = d.getSpecialtyIds().isEmpty()
                        ? "(none)"
                        : d.getSpecialtyIds().toString();
                docTable.getItems().add(new DoctorRow(
                        d.getId(),
                        d.getFirstName() + " " + d.getLastName(),
                        specs));
            }

            // doctor dropdown in availability form
            Doctor prev = availDoc.getValue();
            availDoc.getItems().setAll(doctors);
            if (prev != null) {
                doctors.stream()
                        .filter(d -> d.getId() == prev.getId())
                        .findFirst()
                        .ifPresent(availDoc::setValue);
            }
        });
        task.setOnFailed(e -> availStatus.getItems().setAll(
                "Error: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    private void handleAddDoctor() {
        int doctorId;
        try { doctorId = Integer.parseInt(Doctors_ID.getText().trim()); }
        catch (NumberFormatException e) {
            availStatus.getItems().setAll("Doctor ID must be a number.");
            return;
        }

        String first = Doctors_FN.getText().trim();
        String last  = Doctors_LN.getText().trim();
        if (first.isEmpty() || last.isEmpty()) {
            availStatus.getItems().setAll("First and last name are required.");
            return;
        }

        Specialty spec = docSpecialty.getValue();
        if (spec == null) {
            availStatus.getItems().setAll("Pick a specialty.");
            return;
        }

        Task<Void> task = new Task<>() {
            @Override protected Void call() {
                receptionist.registerDoctor(doctorId, first, last, spec.getId());
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            availStatus.getItems().setAll("Doctor added.");
            Doctors_ID.clear();
            Doctors_FN.clear();
            Doctors_LN.clear();
            docSpecialty.getSelectionModel().clearSelection();
            refreshDoctors();
        });
        task.setOnFailed(e -> availStatus.getItems().setAll(
                "Error: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    private void handleAddSlot() {
        Doctor doctor = availDoc.getValue();
        LocalDate date = availDate.getValue();
        LocalTime start = availStart.getValue();

        if (doctor == null || date == null || start == null) {
            availStatus.getItems().setAll("Doctor, date and start time are required.");
            return;
        }

        DayOfWeek day = date.getDayOfWeek();
        if (day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY) {
            availStatus.getItems().setAll("Clinic is closed on weekends.");
            return;
        }
        if (start.isBefore(LocalTime.of(8, 0)) ||
                start.isAfter(LocalTime.of(15, 30)) ||
                start.getMinute() % 30 != 0) {
            availStatus.getItems().setAll(
                    "Slots are 08:00–16:00, on the hour or half hour.");
            return;
        }

        Task<Void> task = new Task<>() {
            @Override protected Void call() {
                receptionist.manageAvailability(doctor.getId(), date, start);
                return null;
            }
        };
        task.setOnSucceeded(e -> {
            availStatus.getItems().setAll("Slot added: " + date + " " + start);
            refreshAvailList();
        });
        task.setOnFailed(e -> availStatus.getItems().setAll(
                "Error: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    private void refreshAvailList() {
        Doctor doctor = availDoc.getValue();
        LocalDate date = availDate.getValue();
        if (doctor == null || date == null) {
            avilList.getItems().clear();
            return;
        }

        Task<List<TimeAppointment>> task = new Task<>() {
            @Override protected List<TimeAppointment> call() {
                return receptionist.getSlotsForDoctorsOnDate(doctor.getId(), date);
            }
        };
        task.setOnSucceeded(e -> {
            avilList.getItems().clear();
            for (TimeAppointment slot : task.getValue()) {
                avilList.getItems().add(
                        slot.getStartTime() + " – " + slot.getEndTime()
                                + "  (id=" + slot.getId() + ")");
            }
            availStatus.getItems().setAll(
                    task.getValue().size() + " slot(s) on " + date);
        });
        task.setOnFailed(e -> availStatus.getItems().setAll(
                "Error: " + task.getException().getMessage()));
        new Thread(task).start();
    }

    //Appointment handlers

    //repopulate ComboBox Slot when doctorID or date changes
    private void refreshSlots() {
        String docText = ApptDoctorID.getText().trim();
        LocalDate date = ApptDate.getValue();
        if (docText.isEmpty() || date == null) {
            ApptSlot.getItems().clear();
            return;
        }

        int doctorId;
        try {
            doctorId = Integer.parseInt(docText);
        } catch (NumberFormatException e) {
            ApptStatus.setText("Invalid DoctorID format");
            return;
        }

        Task<List<LocalTime>> task = new Task<>() {
            @Override
            protected List <LocalTime> call() {
                return receptionist.viewAvailability(doctorId, date);
            }
        };

        task.setOnSucceeded(e -> {
            ApptSlot.getItems().setAll(task.getValue());
            ApptSlot.getSelectionModel().clearSelection();
            ApptStatus.setText(task.getValue().size() + "slots available.");
        });
        task.setOnFailed(e -> ApptStatus.setText("Error" + task.getException().getMessage()));
        new Thread(task).start();
    }

    //Booking appointments
    //checking for correct format
    private void handleBooking() {
        int patientId, doctorId;
        try {
            patientId = Integer.parseInt(ApptPatientID.getText().trim());
        } catch (NumberFormatException e) {
            ApptStatus.setText("Wrong patient id format");
            return;
        }

        try {
            doctorId = Integer.parseInt(ApptDoctorID.getText().trim());
        } catch (NumberFormatException e) {
            ApptStatus.setText("Wrong doctor id format");
            return;
        }

        LocalDate date = ApptDate.getValue();
        LocalTime time = ApptSlot.getValue();
        if(date == null || time == null) {
            ApptStatus.setText("Pick a date and time slot");
            return;
        }

        Task<Integer> task = new Task<>(){
            @Override protected Integer call(){
                int availabilityId = receptionist.findAvailabilityId(doctorId, date, time);
                if (availabilityId <= 0)
                    throw new IllegalStateException("Slot doesn't exist");
                return receptionist.bookAppointment(patientId, availabilityId);
            }
        };
        task.setOnSucceeded( e ->{
            ApptStatus.setText("Appointment booked");
            refreshSlots();
            refreshAppointment();
        });
        task.setOnFailed(e -> ApptStatus.setText("Error" + task.getException().getMessage()));
        new Thread(task).start();
    }

    //Canceling appointments
    private void handleCancelAppt(){
        int apptId;
        try { apptId = Integer.parseInt(ApptCancelID.getText().trim());}
        catch (NumberFormatException e){
            ApptStatus.setText("Appointment ID format must be a number");
            return;
        }

        Task<Void> task = new Task<>(){
           @Override protected Void call(){
               receptionist.cancelAppointment(apptId);
               return null;
           }
        };
        task.setOnSucceeded( e ->{
            ApptStatus.setText("Appointment cancelled");
            refreshSlots();
            refreshAppointment();
        });
        task.setOnFailed(e -> ApptStatus.setText("Error" + task.getException().getMessage()));
        new Thread(task).start();

    }

    // loading appointments and resolve availibility_id to a readable date and/or time
    private void refreshAppointment() {
        String filter = ApptFilter.getValue() == null ? "All" : ApptFilter.getValue();

        Task<List<Appointment>> task = new Task<>() {
            @Override
            protected List<Appointment> call() {
                List<Appointment> all = receptionist.getAppointments();
                if ("All".equals(filter)) return all;
                return all.stream()
                        .filter(a -> a.getStatus().equals(filter))
                        .toList();
            }
        };
        task.setOnSucceeded( e-> {
            ApptTable.getItems().clear();
            for (Appointment a : task.getValue()){
                TimeAppointment slot = receptionist.getAvailability(a.getAvailabilityId());

                String when = (slot == null)
                        ? "(unknown slot)"
                        : slot.getDate() + " " + slot.getStartTime();
                ApptTable.getItems().add(new AppointmentRow( a.getId(), a.getPatientId(), when, a.getStatus()));
            }
        });
        task.setOnFailed( e -> ApptStatus.setText("Error" + task.getException().getMessage()));
        new Thread(task).start();
    ;}

    //Patient border pane
    private BorderPane PatientPane(){
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Name:"), 0,0 ); form.add(Patient_name, 1, 0);
        form.add(new Label("Phone:"), 0,1 ); form.add(Patient_phone, 1, 1);
        form.add(new Label("Address:"), 0,2 ); form.add(Patient_address, 1, 2);
        form.add(new Label("ID:"), 0,3); form.add(Patient_ID, 1, 3);
        form.add(new Label("Email:"), 0,4 ); form.add(Patient_email, 1, 4);
        form.add(new Label("Doctor Name"), 0,5 ); form.add(Doctor_name, 1, 5);

        HBox buttonRow = new HBox(10, add, update, search, exit);
        VBox bottom = new VBox(10, requiredLabel, buttonRow);

        BorderPane pane = new BorderPane();
        pane.setCenter(form);
        pane.setBottom(bottom);
        return pane;
    }

    private BorderPane AppointmentPane(){
        //Booking form
        GridPane bookForm = new GridPane();
        bookForm.setHgap(10);
        bookForm.setVgap(10);
        bookForm.setPadding(new Insets(10));
        bookForm.add(new Label("Patient ID:"), 0, 0); bookForm.add(ApptPatientID, 1, 0);
        bookForm.add(new Label("Doctor ID:"), 0, 1); bookForm.add(ApptDoctorID, 1, 1);
        bookForm.add(new Label("Date:"), 0, 2); bookForm.add(ApptDate, 1, 2);
        bookForm.add(new Label("Slot:"), 0, 3); bookForm.add(ApptSlot, 1, 3);

        Button bookButton = new Button("Book Appointment");
        bookButton.setOnAction(e -> handleBooking());
        bookForm.add(bookButton, 1, 4);

        //tables
        TableColumn<AppointmentRow, Number> idCol = new TableColumn<> ("ID");
        idCol.setCellValueFactory( d -> new SimpleIntegerProperty(d.getValue().Id()));
        TableColumn<AppointmentRow, Number> pidCol= new TableColumn<> ("Patient ID");
        pidCol.setCellValueFactory( d -> new SimpleIntegerProperty(d.getValue().patientID()));
        TableColumn<AppointmentRow, String> WhenCol = new TableColumn<> ("Appointment time");
        WhenCol.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().when()));
        TableColumn<AppointmentRow, String> stCol = new TableColumn<> ("ID");
        stCol.setCellValueFactory( d -> new SimpleStringProperty(d.getValue().status()));

        ApptTable.getColumns().setAll(List.of(idCol, pidCol, WhenCol, stCol));
        ApptTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //Button controls
        Button cancelButton =  new Button("Cancel Appointment");
        cancelButton.setOnAction(e -> handleCancelAppt());

        ApptFilter.setOnAction( e -> refreshAppointment());
        ApptFilter.getSelectionModel().selectFirst();

        HBox bottom = new HBox(10, new Label("Filter:"), ApptFilter, new Label("Cancel ID:"), ApptCancelID, cancelButton, ApptStatus);
        bottom.setPadding(new Insets(10));

        //slot refresh
        ApptDoctorID.textProperty().addListener((o, a, b) -> refreshSlots());
        ApptDate.valueProperty().addListener((o, a, b) -> refreshSlots());

        BorderPane pane = new BorderPane();
        pane.setTop(bookForm);
        pane.setCenter(ApptTable);
        pane.setBottom(bottom);

        refreshAppointment(); //initial load
        return pane;

    }

    //Doctor Pane
private BorderPane DoctorPane(){
   //add doctor form
    GridPane addForm = new GridPane();
    addForm.setHgap(10);
    addForm.setVgap(10);
    addForm.setPadding(new Insets(10));

    addForm.add(new Label("Doctor ID:"), 0, 0); addForm.add(Doctors_ID,1,0);
    addForm.add(new Label("First name:"), 0, 1); addForm.add(Doctors_FN,1,1);
    addForm.add(new Label("Last name:"), 0, 2); addForm.add(Doctors_LN,1,2);
    addForm.add(new Label("Specialty:"), 0, 3); addForm.add(docSpecialty,1,3);

    Button addDoctorBtn = new Button("Add Doctor");
    addDoctorBtn.setOnAction(e ->handleAddDoctor());
    addForm.add(addDoctorBtn, 1, 4);

    //Doctor table
    TableColumn<DoctorRow, Number> idCol = new TableColumn<>("ID");
    idCol.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().id()));

    TableColumn<DoctorRow, String> nameCol = new TableColumn<>("Name");
    nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().name()));

    TableColumn<DoctorRow, String> specCol = new TableColumn<>("Specialties");
    specCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().specialities()));

    docTable.getColumns().setAll(List.of(idCol, nameCol, specCol));
    docTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    docTable.setPrefHeight(200);

    //Availability form
    GridPane availForm = new GridPane();
    availForm.setHgap(10);
    availForm.setVgap(10);
    availForm.setPadding(new Insets(10));

    availForm.add(new Label("Doctor:"), 0, 0); availForm.add(availDoc, 1, 0);
    availForm.add(new Label("Date:"), 0, 1); availForm.add(availDate, 1, 1);
    availForm.add(new Label("Time:"), 0, 2); availForm.add(availStart, 1, 2);

    Button addSlotsBtn = new Button("Add Slot");
    Button showSlotsBtn = new Button("Show Slots");
    addSlotsBtn.setOnAction(e -> handleAddSlot());
    showSlotsBtn.setOnAction(e-> refreshAvailList());
    HBox availButtons = new HBox(10 , addSlotsBtn, showSlotsBtn);
    availForm.add(availButtons, 1, 3);


    //populate start time combo 08:00 to 15:30 every 30 mins
    List<LocalTime> times = new ArrayList<>();
    for (LocalTime t = LocalTime.of(8, 0);
         !t.isAfter(LocalTime.of(15, 30));
         t = t.plusMinutes(30)) {
        times.add(t);
    }
    availStart.getItems().setAll(times);

    //Slot list
    //availStatus in availBox to make a pane list to notify of errors -> excluded to keep ui clean
    VBox availBox = new VBox(10, availForm, avilList);
    avilList.setPrefHeight(200);
    avilList.setMinHeight(120);
    avilList.setPrefWidth(300);

    VBox.setVgrow(avilList, Priority.ALWAYS);

    //layout
    VBox left  = new VBox(10, addForm, docTable);
    VBox right = new VBox(10, availBox);
    HBox top   = new HBox(20, left, right);
    top.setPadding(new Insets(10));

    BorderPane pane = new BorderPane();
    pane.setCenter(top);
    pane.setBottom(D_exit);
    BorderPane.setMargin(D_exit, new Insets(10));

    //listening for refreshes
    availDoc.valueProperty().addListener((o, a, b) -> refreshAvailList());
    availDate.valueProperty().addListener((o, a, b) -> refreshAvailList());

    //restricting availDate to weekdays
    availDate.setDayCellFactory(picker -> new DateCell() {
        @Override
        public void updateItem(LocalDate date, boolean empty) {
            super.updateItem(date, empty);
            if (empty || date == null) { setDisable(true); return; }
            DayOfWeek day = date.getDayOfWeek();
            boolean weekend = day == DayOfWeek.SATURDAY || day == DayOfWeek.SUNDAY;
            boolean past = date.isBefore(LocalDate.now());
            setDisable(weekend || past);
            if (weekend) setStyle("-fx-background-color: #ffdddd;");
        }
    });

    D_exit.setOnAction(e -> {
        Stage stage = (Stage) D_exit.getScene().getWindow();
        stage.close();
    });

    //initial load
    refreshSpecialties();
    refreshDoctors();
    return pane;

}

    //start
    @Override
    public void start(Stage stage) throws IOException {
        TabPane tabs = new TabPane();

        Tab patientsTab = new Tab("Patients", PatientPane());
        patientsTab.setClosable(false);

        Tab apptsTab = new Tab("Appointments", AppointmentPane());
        apptsTab.setClosable(false);

        Tab doctorsTab = new Tab("Doctors", DoctorPane());
        doctorsTab.setClosable(false);

        tabs.getTabs().addAll(patientsTab, apptsTab, doctorsTab);

        Scene scene = new Scene(tabs, 1000, 600);
        stage.setTitle("Patient Database");
        stage.setScene(scene);

        stage.setMaxHeight(1200);
        stage.setMinHeight(400);
        stage.setMaxWidth(1600);
        stage.setMinWidth(600);

        add.setOnAction(e -> handleAdd());
        update.setOnAction(e -> handleUpdate());
        search.setOnAction(e -> handleSearch());
        exit.setOnAction(e -> stage.close());

        stage.show();
    }


}