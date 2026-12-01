package com.groupproject.gpgui;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.List;

//loading data from JSON files
public class DataImporter {

    //ObjectMapper can convert between JSON & Java objects
    private final ObjectMapper mapper = new ObjectMapper();
//loads doctor information from JSON file
    public List<Doctor> loadDoctors() throws Exception {

        try (InputStream input = new FileInputStream("data/doctors.JSON")) {
            return mapper.readValue(input, new TypeReference<List<Doctor>>() {});
        }

    }
// loads specialty information from JSON file
    public List<Specialty> loadSpecialties() throws Exception {

        try (InputStream input = new FileInputStream("data/specialties.JSON")) {
            return mapper.readValue(input, new TypeReference<List<Specialty>>() {});
        }
    }
}
