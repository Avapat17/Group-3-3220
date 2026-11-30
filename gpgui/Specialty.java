package com.groupproject.gpgui;

//each doctor speciality is represented by this class, which contains the specialty's id and name
//a doctor can have multiple specialties, and each specialty can be associated with multiple doctors
//this class is used to manage the specialties in the database and to retrieve the specialties associated with a doctor
// - AM

public class Specialty {

    private int id;
    private String name;

    public Specialty() {}

//creates specialty using id and name
    public Specialty(int id, String name) {
        this.id = id;
        this.name = name;
    }
    public int getId() { return id; }
    public String getName() { return name; }
    
}

