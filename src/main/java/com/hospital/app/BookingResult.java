package com.hospital.app;

public sealed interface BookingResult
        permits BookingResult.Success, BookingResult.Failure {

    record Success(Appointment appointment) implements BookingResult {
    }

    record Failure(String message) implements BookingResult {
    }
}
