package com.groupproject.gpgui;

// this class represents a patient in the system, including their personal information and the doctor they are associated with
// it provides methods for registering a patient and cancelling appointments, interacting with the Receptionist class to perform these operations
// - AM

public class Patient {

    private final int id;
    private final String name, phone, email, address, doctorName;

    public Patient(int id, String name, String phone, String email,
                    String address, String doctorName){
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.doctorName = doctorName;
    }

    public int getId() {return id;}
    public String getName() {return name;}
    public String getPhone() {return phone;}
    public String getEmail() {return email;}
    public String getAddress() {return address;}
    public String getDoctorName() {return doctorName;}

    private final Receptionist patientManager =
        new Receptionist(new ReceptionistDatabase());

    public void registerPatient(String name, String phone,
                               String email, String address,
                               String doctorName) {
        patientManager.registerPatient(name, phone, email, address, doctorName);
    }

    public void cancelAppointment(int appointmentId) {
        patientManager.cancelAppointment(appointmentId);
    }

}