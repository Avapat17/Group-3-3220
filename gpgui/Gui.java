package com.groupproject.gpgui;

import javafx.application.Application;
import javafx.beans.binding.When;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.concurrent.Task;
import net.bytebuddy.asm.Advice;


import javax.print.Doc;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;


public class Gui extends Application {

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
    private final TableView<Appointment>ApptTable = new TableView<>();

    //Display only row so the table can show readable date/time
    public record Appointment(int id, int patientID, String when, String status){}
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
            ApptStatus.getText(task.getValue().size() + "slots available.");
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
            doctorId = Integer.parseInt(ApptPatientID.getText().trim());
        } catch (NumberFormatException e) {
            ApptStatus.setText("Wrong docotr id format");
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
                int availabilityId = Receptionist.findAvailabilityId(doctorId, date, time);
                if (availabilityId <= 0)
                    throw new IllegalStateException("Slot doesn't exist");
                return Receptionist.BookAppointment(patientId, availabilityId);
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
                List<Appointment> all = Receptionist.getAppointments();
                if ("All".equals(filter)) return all;
                return all.stream()
                        .filter(a -> a.getStatus().equals(filter))
                        .toList();
            }
        };
        task.setOnSucceeded( e-> {
            ApptTable.getItems().clear();
            for (Appointment a : task.getValue()){
                TimeAppointment slot = Receptionist.getAvailability(a.getAvailabilityId());

                String when = (slot == null)
                        ? "(unknown slot)"
                        ? slot.getDate() + " " + slot.getStartTime();
                ApptTable.getItems().add(new AppointmentRow( a.getID(), a.getPatientId(), when, a.getStatus()));
            }
        });
        task.setOnFailed( e -> ApptStatus.setText("Error" + task.getException().getMessage()));
        new Thread(task).start(
    }

    //Patient border pane
    private BorderPane PatientPane(){
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Name:"), 0,0 ); form.add("Patient_name", 1, 0);
        form.add(new Label("Phone:"), 0,1 ); form.add("Patient_phone", 1, 1);
        form.add(new Label("Address:"), 0,2 ); form.add("Patient_address", 1, 2);
        form.add(new Label("ID:"), 0,3); form.add("Patient_ID", 1, 3);
        form.add(new Label("Email:"), 0,4 ); form.add("Patient_email", 1, 4);
        form.add(new Label("Doctor Name"), 0,5 ); form.add("Doctor_name", 1, 5);

        HBox buttonRow = new HBox(10, add, update, search, exit);
        Vbox bottom = new VBox(10, requiredLabel, buttonRow);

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
        bookForm.add(new Label("Date ID:"), 0, 2); bookForm.add(ApptDate, 1, 2);
        bookForm.add(new Label("Slot ID:"), 0, 3); bookForm.add(ApptSlot, 1, 3);

        Button bookButton = new Button("Book Appointment");
        bookButton.setAction(e -> handleBooking());
        bookForm.add(bookButton, 1, 4);

        //tables
        TableColumn<AppointmentRow, Number> idCol = new TableColumn<> ("ID");
        idCol.setCellValueFactory( d -> new simpleIntergerProperty(d.getValue().id()));
        TableColumn<AppointmentRow, Number> pidCol= new TableColumn<> ("Patient ID");
        pidCol.setCellValueFactory( d -> new simpleIntergerProperty(d.getValue().id()));
        TableColumn<AppointmentRow, String> WhenCol = new TableColumn<> ("When");
        WhenCol.setCellValueFactory( d -> new simpleIntergerProperty(d.getValue().id()));
        TableColumn<AppointmentRow, String> stCol = new TableColumn<> ("ID");
        stCol.setCellValueFactory( d -> new simpleIntergerProperty(d.getValue().id()));

        ApptTable.getColumns().setAll(List.of(idCol, pidCol, WhenCol, stCol));
        ApptTable.getColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        //Button controls
        Button cancelButton =  new Button("Cancel Appointment");
        cancelButton.setOnAction(e -> handleCancelAppt());

        ApptFilter.setOnAction( e -> refreshAppointment());
        ApptFilter.getSelectionModel().selectFirst();

        Hbox bottom = new HBox(10, new Label("Filter:"), ApptFilter, new Label("Cancel ID:"), ApptCancelID, cancelButton, ApptStatus);
        bottom.setPadding(new Insets(10));

        //slot refresh
        ApptDoctorID.textProperty().addListener((0, a, b) -> refreshSlots());
        ApptDate.valueProperty().addListener((0, a, b) -> refreshSlots());

        BorderPane pane = new BorderPane();
        pane.setTop(bookForm);
        pane.setCenter(ApptTable);
        pane.setBottom(bottom);

        refreshAppointment(); //initial load
        return pane;

    }

    //Doctor Pane


    //Patient page
    @Override
    public void start(Stage stage) throws IOException {

        BorderPane root = new BorderPane();


        //Ui element arrangements
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label ("Name:"), 0,0);
        form.add(Patient_name, 1, 0);
        form.add(new Label ("Phone:"), 0,1);
        form.add(Patient_phone, 1, 1);
        form.add(new Label ("Address:"), 0,2);
        form.add(Patient_address, 1, 2);
        form.add(new Label ("ID:"), 0,3);
        form.add(Patient_ID, 1, 3);
        form.add(new Label ("email:"), 0,4);
        form.add(Patient_email, 1, 4);
        form.add(new Label ("Doctor name:"), 0,5);
        form.add(Doctor_name, 1, 5);


        //button and label location
        HBox buttonRow = new HBox(10,add,update,search,exit);
        VBox bottom = new VBox(10, requiredLabel,buttonRow);

        //placing everything
        root.setCenter(form);
        root.setBottom(bottom);

        Scene scene = new Scene(root, 400,300);
        stage.setTitle("Patient Database");
        stage.setScene(scene);

        //Window size Manipulation
        stage.setMaxHeight(1000);
        stage.setMinHeight(200);
        stage.setMaxWidth(900);
        stage.setMinWidth(200);
        //gui controls

        //adds new patient to profile
        add.setOnAction(e -> handleAdd());

        //update Patient info
        update.setOnAction(e -> handleUpdate());

        //search for patient in database
        search.setOnAction(e-> handleSearch());

        //close Window
        exit.setOnAction(e -> stage.close());

        stage.show();
    }

}