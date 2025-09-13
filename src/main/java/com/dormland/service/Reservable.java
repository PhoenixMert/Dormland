// src/main/java/com/dormland/service/Reservable.java
package com.dormland.service;

import com.dormland.model.Reservation;
import com.dormland.model.Student;
import com.dormland.model.Facility;
import java.time.LocalDate;

public interface Reservable {
    Reservation makeReservation(Student student, Facility facility, String timeSlot, LocalDate date, String duration);
    boolean cancelReservation(String reservationId, String studentId);
}
