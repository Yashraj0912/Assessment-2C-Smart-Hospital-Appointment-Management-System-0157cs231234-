package com.hospital.app;

import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int id,
        String patientName,
        String doctorName,
        LocalDate date,
        LocalTime time,
        double fee,
        String status
) {
    public Appointment cancel() {
        return new Appointment(
                id, patientName, doctorName, date, time, fee, "CANCELLED"
        );
    }
}
