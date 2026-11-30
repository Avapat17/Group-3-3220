package com.groupproject.gpgui;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

// this class manages the database operations related to patients, including adding, modifying, and finding patients
// it interacts with the ReceptionistDatabase class to perform these operations and ensures that the necessary tables are created if they do not exist
// - AM

public class PatientDatabase {

    private final ReceptionistDatabase database;

    public PatientDatabase() {
        this(new ReceptionistDatabase());
    }

    public PatientDatabase(ReceptionistDatabase database) {
        if (database == null) {
            throw new IllegalArgumentException("Database cannot be null.");
        }

        this.database = database;
    }

    public int addPatient(String name, String phone,
                          String email, String address,
                          String doctorName) {

        String sql = """
            INSERT INTO patient (name, phone, email, address, doctor_name)
            VALUES (?, ?, ?, ?, ?)
            """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, phone);
            statement.setString(3, email);
            statement.setString(4, address);
            statement.setString(5, doctorName);
            statement.executeUpdate();

            try (Statement idStatement = connection.createStatement();
                 ResultSet result = idStatement.executeQuery(
                    "SELECT last_insert_rowid()")) {
                if (!result.next()) {
                    throw new SQLException("Failed to retrieve patient ID.");
                }
                return result.getInt(1);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not add patient.", e);
        }
    }

    public void modifyPatient(int patientId, String name, String phone,
                              String email, String address,
                              String doctorName) {

        String sql = """
            UPDATE patient
            SET name = ?, phone = ?, email = ?, address = ?, doctor_name = ?
            WHERE id = ?
            """;

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);
            statement.setString(2, phone);
            statement.setString(3, email);
            statement.setString(4, address);
            statement.setString(5, doctorName);
            statement.setInt(6, patientId);

            if (statement.executeUpdate() == 0) {
                throw new IllegalStateException("Patient not found.");
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not update patient.", e);
        }
    }

    public void findPatient(int patientId) {

        String sql = "SELECT * FROM patient WHERE id = ?";

        try (Connection connection = database.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, patientId);

            try (ResultSet results = statement.executeQuery()) {
                if (results.next()) {
                    System.out.println("Patient found: " + results.getString("name")
                        + ", Doctor: " + results.getString("doctor_name"));
                } else {
                    throw new IllegalStateException("Patient not found.");
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Could not search patient.", e);
        }
    }
}
