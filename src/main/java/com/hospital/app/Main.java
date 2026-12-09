package com.hospital.app;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;
import java.util.function.Supplier;

public class Main {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm");

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            HospitalService hospitalService = new HospitalService();
            ReportService reportService = new ReportService(hospitalService);

            Supplier<String> heading =
                    () -> "HOSPITAL APPOINTMENT MANAGEMENT";

            System.out.println("========================================");
            System.out.println(heading.get());
            System.out.println("========================================");

            boolean running = true;

            while (running) {
                printMenu();
                System.out.print("Enter your choice: ");
                String input = scanner.nextLine().strip();

                if (input.isBlank()) {
                    System.out.println("Choice cannot be blank.");
                    continue;
                }

                try {
                    int choice = Integer.parseInt(input);

                    switch (choice) {
                        case 1 -> hospitalService.displayAllDoctors();

                        case 2 -> {
                            System.out.print("Enter specialization: ");
                            hospitalService.searchDoctorsBySpecialization(
                                    scanner.nextLine()
                            );
                        }

                        case 3 -> {
                            int patientId = readInt(scanner, "Enter patient ID: ");
                            hospitalService.searchPatientById(patientId);
                        }

                        case 4 -> bookAppointment(scanner, hospitalService);

                        case 5 -> hospitalService.displayAllAppointments();

                        case 6 -> {
                            int id = readInt(scanner, "Enter appointment ID: ");
                            hospitalService.searchAppointmentById(id);
                        }

                        case 7 -> {
                            int id = readInt(scanner, "Enter appointment ID: ");
                            hospitalService.cancelAppointment(id);
                        }

                        case 8 -> hospitalService.displayTodaysAppointments();

                        case 9 -> reportService.generateHospitalReport();

                        case 10 -> reportService.generateAsyncReport();

                        case 11 -> hospitalService.displayDoctorsWithFeeAbove600();

                        case 12 -> hospitalService.displayDoctorsSortedByFee();

                        case 13 -> hospitalService.demonstrateFunctionalInterfaces();

                        case 14 -> {
                            running = false;
                            System.out.println("Thank you for using the system.");
                        }

                        default -> System.out.println("Invalid menu choice.");
                    }

                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid whole number.");
                } catch (DateTimeParseException e) {
                    System.out.println("Invalid date/time. Use yyyy-MM-dd and HH:mm.");
                } catch (Exception e) {
                    System.out.println("Operation failed: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println(" 1.  Display all doctors");
        System.out.println( "2.  Search doctor by specialization");
        System.out.println("3.  Search patient by ID");
        System.out.println("4.  Book appointment");
        System.out.println(" 5.  Display all appointments");
        System.out.println(" 6.  Search appointment entering  ID");
        System.out.println(" 7.  Cancel your  appointment");
        System.out.println("8.  Display today's appointments");
        System.out.println("9.  Generate hospital report");
        System.out.println("10. Generate async report");
        System.out.println(" 11. Filter doctors with fee above Rs.600");
        System.out.println(" 12. Sort doctors by consultation fee");
        System.out.println("13. Demonstrate functional interfaces");
        System.out.println(" 14. Exit");

    }

    private static int readInt(Scanner scanner, String message) {
        System.out.print(message);
        String value = scanner.nextLine().strip();

        if (value.isBlank()) {
            throw new NumberFormatException("Input cannot be blank.");
        }

        return Integer.parseInt(value);
    }

    private static void bookAppointment(
            Scanner scanner,
            HospitalService hospitalService
    ) {
        int patientId = readInt(scanner, "Enter patient ID: ");
        int doctorId = readInt(scanner, "Enter doctor ID: ");

        System.out.print("Enter appointment date (yyyy-MM-dd): ");
        LocalDate date = LocalDate.parse(scanner.nextLine().strip(), DATE_FORMAT);

        System.out.print("Enter appointment time (HH:mm): ");
        LocalTime time = LocalTime.parse(scanner.nextLine().strip(), TIME_FORMAT);

        BookingResult result =
                hospitalService.bookAppointment(patientId, doctorId, date, time);

        // Pattern matching for the sealed result type (Java 21+).
        switch (result) {
            case BookingResult.Success success -> {
                Appointment appointment = success.appointment();

                System.out.println("your Appointment ID : " + appointment.id());
                System.out.println("Patient Name   : " + appointment.patientName());
                System.out.println("Doctor Name    : " + appointment.doctorName());
                System.out.println("Date of thew appointment            : "
                        + appointment.date().format(
                                DateTimeFormatter.ofPattern("dd-MM-yyyy")
                        ));
                System.out.println("Time           : "
                        + appointment.time().format(
                                DateTimeFormatter.ofPattern("hh:mm a")
                        ));
                System.out.println("Consultation Fee: Rs." + appointment.fee());
                System.out.println("Status         : " + appointment.status());
                System.out.println("Appointment booked successfully.");
            }
            case BookingResult.Failure failure ->
                    System.out.println("Booking failed: " + failure.message());
        }
    }
}
