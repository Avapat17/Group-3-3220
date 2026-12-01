import java.time.LocalDate;
import java.time.LocalTime;
import java.time.DayOfWeek;

public class TimeAppointment {
    //Stores appointment id, doctor id, date and appointment starttime, private classes so no other classes can change them -NP
    private int id;
    private int doctorId;
    private LocalDate date;
    private LocalTime startTime;

    public TimeAppointment(int id, int doctorId,
                           LocalDate date, LocalTime startTime) {
    // Checks that the ID are valid - NP
        if (id <= 0 || doctorId <= 0) {
            throw new IllegalArgumentException("Invalid Doctor ID");
        }

        if (date == null || startTime == null) {
            throw new IllegalArgumentException("Please enter the required data and time");
        }
    // Does not allow appointments to be booked on the weekends - NP
        if (date.getDayOfWeek() == DayOfWeek.SATURDAY ||
            date.getDayOfWeek() == DayOfWeek.SUNDAY) {
            throw new IllegalArgumentException("Please book during clinic's open hours.");
        }
    //Make sure the appointments are booked during clinic working hours and only allowes 30 minute appointment times -NP
        if (startTime.isBefore(LocalTime.of(8, 0)) ||
        	    startTime.isAfter(LocalTime.of(15, 30)) ||
        	    startTime.getMinute() % 30 != 0) {

        	    throw new IllegalArgumentException("Invalid appointment time, please enter a valid appointment.");
        	}

        this.id = id;
        this.doctorId = doctorId;
        this.date = date;
        this.startTime = startTime;
    }

    public int getId() {
        return id;
    }

    public int getDoctorId() {
        return doctorId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }
}
