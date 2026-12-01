public class Appointment {
    // storing the appointment ID, patient ID, availalility, booking status. The IDs do not change when appointment is created only status changes -NP
    private final int id;
    private final int patientId;
    private final int availabilityId;
    private String status;

    public Appointment(int id, int patientId,
                       int availabilityId, String status) {
        
        //checks  that all of the inputted IDs are valid, stops the possiblility of invalid appointments being created -NP
        if (id <= 0 || patientId <= 0 || availabilityId <= 0) {
            throw new IllegalArgumentException("Invalid ID.");
        }

        //Only allows "Booked" or "Cancelled" as the appointment status -NP
        if (!"Booked".equals(status) &&
            !"Cancelled".equals(status)) {
            throw new IllegalArgumentException("Invalid status.");
        }

        this.id = id;
        this.patientId = patientId;
        this.availabilityId = availabilityId;
        this.status = status;
    }
    // getter methods are allowing other classes to access the ids private attribute without changing the values -NP
    public int getId() {
        return id;
    }

    public int getPatientId() {
        return patientId;
    }

    public int getAvailabilityId() {
        return availabilityId;
    }

    public String getStatus() {
        return status;
    }
    //Changes the appointment status when it is cancelled -NP
    public void cancelAppointment() {
        status = "Cancelled";
    }
}
