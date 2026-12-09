package com.hospital.app;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class HospitalService {

    private final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr.Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr.Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr.Neha", "Dentis", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    // Sample patient records: the assessment does not provide patient data.
    private final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul", 25),
            202, new Patient(202, "Priya", 30),
            203, new Patient(203, "Aman", 22),
            204, new Patient(204, "Sneha", 28),
            205, new Patient(205, "Rohit", 35)
    );

    private final List<Appointment> appointments = new ArrayList<>();
    private int nextAppointmentId = 5001;

    public void displayAllDoctors() {
        doctors.forEach(System.out::println);
    }

    public void searchDoctorsBySpecialization(String specialization) {
        if (specialization == null || specialization.isBlank()) {
            System.out.println("Specialization cannot be blank.");
            return;
        }

        List<Doctor> matches = doctors.stream()
                .filter(d -> d.specialization().equalsIgnoreCase(specialization.strip()))
                .toList();

        if (matches.isEmpty()) {
            System.out.println("No doctor found for that specialization.");
        } else {
            matches.forEach(System.out::println);
        }
    }

    public void searchPatientById(int patientId) {
        Optional<Patient> patient = Optional.ofNullable(patients.get(patientId));

        patient.ifPresentOrElse(
                System.out::println,
                () -> System.out.println("Patient not found.")
        );
    }

    public void displayDoctorsWithFeeMoreThan600() {
        Predicate<Doctor> feeAbove600 = doctor -> doctor.fee() > 600;

        doctors.stream()
                .filter(feeAbove600)
                .forEach(System.out::println);
    }

    public void displayDoctorsSortedByFee() {
        doctors.stream()
                .sorted(Comparator.comparingDouble(Doctor::fee))
                .forEach(System.out::println);
    }

    public void demonstrateFunctionalInterfaces() {
        Predicate<Doctor> feeCondition = doctor -> doctor.fee() > 600;
        Function<Doctor, String> nameToUpperCase =
                doctor -> doctor.name().toUpperCase();
        Consumer<Doctor> printDoctor = System.out::println;

        System.out.println("Doctors with fee above 600:");
        doctors.stream().filter(feeCondition).forEach(printDoctor);

        System.out.println("Doctor names in uppercase:");
        doctors.stream().map(nameToUpperCase).forEach(System.out::println);
    }

    public BookingResult bookAppointment(int patientId, int doctorId, LocalDate date, LocalTime time) {
        Optional<Patient> patient = Optional.ofNullable(patients.get(patientId));

        Optional<Doctor> doctor = doctors.stream()
                .filter(d -> d.id() == doctorId)
                .findFirst();

        if (patient.isEmpty()) {
            return new BookingResult.Failure("Invalid patient ID.");
        }

        if (doctor.isEmpty()) {
            return new BookingResult.Failure("Invalid doctor ID.");
        }

        if (date == null || time == null) {
            return new BookingResult.Failure("Date and time are required.");
        }

        boolean duplicate = appointments.stream().anyMatch(existing ->
                existing.doctorName().equals(doctor.get().name())
                        && existing.date().equals(date)
                        && existing.time().equals(time)
                        && existing.status().equals("BOOKED")
        );

        if (duplicate) {
            return new BookingResult.Failure(
                    "This doctor already has a booked appointment at that date and time."
            );
        }

        Appointment appointment = new Appointment(nextAppointmentId++,
                patient.get().name(),
                doctor.get().name(),
                date,
                time,
                doctor.get().fee(),
                "BOOKED"
        );

        appointments.add(appointment);
        return new BookingResult.Success(appointment);
    }

    public void displayAllAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }

        appointments.forEach(System.out::println);
    }

    public void searchAppointmentById(int appointmentId) {
        appointments.stream()
                .filter(a -> a.id() == appointmentId)
                .findFirst()
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("Appointment not found.")
                );
    }

    public void cancelAppointment(int appointmentId) {
        for (int i = 0; i < appointments.size(); i++) {
            Appointment appointment = appointments.get(i);

            if (appointment.id() == appointmentId) {
                if (appointment.status().equals("CANCELLED")) {
                    System.out.println("Appointment is already cancelled.");
                    return;
                }

                appointments.set(i, appointment.cancel());
                System.out.println("Appointment cancelled successfully.");
                return;
            }
        }

        System.out.println("Appointment not found.");
    }

    public void displayTodaysAppointments() {
        LocalDate today = LocalDate.now();

        List<Appointment> todaysAppointments = appointments.stream()
                .filter(a -> a.date().equals(today))
                .toList();

        if (todaysAppointments.isEmpty()) {
            System.out.println("No appointments scheduled for today.");
        } else {
            todaysAppointments.forEach(System.out::println);
        }
    }

    public List<Appointment> getAppointmentsSnapshot() {
        return List.copyOf(appointments);
    }
}
