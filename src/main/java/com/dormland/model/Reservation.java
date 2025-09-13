package com.dormland.model;

import java.time.LocalDate;
import java.util.UUID;

public class Reservation {
    private String reservationId;
    private Student student;
    private Facility facility;
    private LocalDate date;
    private String timeSlot;
    private String duration;
    private String status;

    // Constructor used by ReservationController when creating a new booking
    public Reservation(Student student, Facility facility, LocalDate date, String timeSlot, String duration) {
        this.reservationId = UUID.randomUUID().toString();
        this.student = student;
        this.facility = facility;
        this.date = date;
        this.timeSlot = timeSlot;
        this.duration = duration;
        this.status = "Reserved";
    }

    // Constructor used when loading from database
    public Reservation(String reservationId, Facility facility, Student student, LocalDate date, String timeSlot, String duration) {
        this.reservationId = reservationId;
        this.student = student;
        this.facility = facility;
        this.date = date;
        this.timeSlot = timeSlot;
        this.duration = duration;
        this.status = "Reserved"; // Default status
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public Student getStudent() {
        return student;
    }

    public void setStudent(Student student) {
        this.student = student;
    }

    public Facility getFacility() {
        return facility;
    }

    public void setFacility(Facility facility) {
        this.facility = facility;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        this.timeSlot = timeSlot;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
