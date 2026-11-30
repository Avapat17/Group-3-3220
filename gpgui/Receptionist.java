package com.groupproject.gpgui;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;
import java.util.List;

// receptionists are responsible for managing patient records, doctor availability, and appointments in the clinic
// this class provides methods for registering patients, updating patient information, searching for patients,
// registering doctors, viewing and managing doctor availability, and cancelling appointments
// interacts with the ReceptionistDatabase and PatientDatabase classes to perform these operations
// - NP & AM

public class Receptionist {

    private final ReceptionistDatabase database;
    private final PatientDatabase patientDatabase;

    public Receptionist(ReceptionistDatabase database) {
        if (database == null) {
            throw new IllegalArgumentException("Database cannot be null.");
        }

        this.database = database;
        this.patientDatabase = new PatientDatabase(database);
    }

    // registers a new patient in the database
    public int registerPatient(String name, String phone,
                               String email, String address,
                               String doctorName) {

        if (name == null || name.isBlank() || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid patient information.");
        }

        // validate then call the database method to add a new patient
        return patientDatabase.addPatient(name, phone, email, address, doctorName);
    }

    //updates patient information in the database
    public void updatePatient(int patientId, String name,
                              String phone, String email,
                              String address, String doctorName) {

        if (patientId <= 0 || name == null || name.isBlank()
                || phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid patient information.");
        }

        //validate then call the database method to update patient information
        patientDatabase.modifyPatient(patientId, name, phone, email, address,
                                      doctorName);
    }

    //searches for a patient in the database by their ID
    public void searchPatient(int patientId) {

        if (patientId <= 0) {
            throw new IllegalArgumentException(
                "Invalid patient ID.");
        }

        //validate then call the database method to find a patient by their ID
        patientDatabase.findPatient(patientId);
    }

    //registers a new doctor in the database
    public void registerDoctor(int doctorId, String firstName,
                               String lastName, int specialtyId) {

        if (doctorId <= 0 || specialtyId <= 0
                || firstName == null || firstName.isBlank()
                || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException(
                "Invalid doctor information.");
        }

        // validate then call the database method to add a new doctor
        database.addDoctor(doctorId, firstName, lastName, specialtyId);
    }

    // searches for doctor's availaibility in the database by their ID and date
    public List<LocalTime> viewAvailability(int doctorId, LocalDate date) {

        // validate inputs
        if (doctorId <= 0 || date == null) {
            throw new IllegalArgumentException(
                "Invalid doctor ID or date.");
        }

        return database.viewAvailability(doctorId, date);
    }

    // manages doctor's availability in the database
    public void manageAvailability(int doctorId, LocalDate date,
                                   LocalTime startTime) {

        if (doctorId <= 0 || date == null || startTime == null) {
            throw new IllegalArgumentException(
                "Doctor, date and time are required.");
        }

        // validate that the date is not on a weekend and the time is within clinic hours
        DayOfWeek day = date.getDayOfWeek();

        if (day == DayOfWeek.SATURDAY ||
            day == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException(
                "The clinic is closed on weekends.");
        }

        // clinic hours are from 8:00 AM to 4:00 PM, with the last appointment starting at 3:30 PM
        LocalTime opening = LocalTime.of(8, 0);
        LocalTime lastStart = LocalTime.of(15, 30);

        // validate that the start time is within clinic hours and is on the hour or half-hour
        if (startTime.isBefore(opening) ||
            startTime.isAfter(lastStart) ||
            startTime.getMinute() % 30 != 0){

            throw new IllegalArgumentException(
                "Invalid appointment time.");
        }

        // validate then call the database method to add availability for the doctor
        database.addAvailability(doctorId, date, startTime);
    }

    // cancels an appointment in the database
    public void cancelAppointment(int appointmentId) {

        if (appointmentId <= 0) {
            throw new IllegalArgumentException(
                "Invalid appointment ID.");
        }

        // validate then call the database method to cancel the appointment
        database.cancelAppointment(appointmentId);
    }
}
