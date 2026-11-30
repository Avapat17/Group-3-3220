public class Appointment {

    private final int id;
    private final int patientId;
    private final int availabilityId;
    private String status;

    public Appointment(int id, int patientId,
                       int availabilityId, String status) {
        
        //checks  that all of the inputted IDs are valid -NP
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
