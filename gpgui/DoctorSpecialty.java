package com.groupproject.gpgui;

    //this class represents the relationship between a doctor and their specialty, including the doctor's ID and the specialty's ID
    //it bridges Doctor and Specialty classes, allowing for the association of multiple specialties with a single doctor and vice versa
    // - AM

public class DoctorSpecialty {

    private int doctorId; 
    private int specialtyId;

    public DoctorSpecialty() {}

    public DoctorSpecialty(int doctorId, int specialtyId) { //creating DoctorSpecialty using doctorID and specialtyID
        this.doctorId = doctorId;
        this.specialtyId = specialtyId;
    }

    public int getDoctorId() { return doctorId; }
    public int getSpecialtyId() { return specialtyId; }
}
