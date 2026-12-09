package com.hospital.app;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Collectors;

public class ReportService {

    private final HospitalService hospitalService;

    public ReportService(HospitalService hospitalService) {
        this.hospitalService = hospitalService;
    }

    public void generateHospitalReport() {
        List<Appointment> appointments =
                hospitalService.getAppointmentsSnapshot();

        long total = appointments.size();

        long booked = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .count();

        long cancelled = appointments.stream()
                .filter(a -> a.status().equals("CANCELLED"))
                .count();

        double revenue = appointments.stream()
                .filter(a -> a.status().equals("BOOKED"))
                .mapToDouble(Appointment::fee)
                .sum();

        Map<String, Long> appointmentsByDoctor = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName,
                        Collectors.counting()
                ));

        System.out.println("""

                ========== HOSPITAL REPORT ==========
                """);
        System.out.println("Total appointments    : " + total);
        System.out.println("Booked appointments   : " + booked);
        System.out.println("Cancelled appointments: " + cancelled);
        System.out.println("Total revenue          : Rs." + revenue);

        System.out.println("\nDoctor-wise appointments:");
        appointmentsByDoctor.forEach(
                (doctor, count) -> System.out.println(doctor + " : " + count)
        );

        appointmentsByDoctor.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .ifPresentOrElse(
                        entry -> System.out.println(
                                "\nDoctor with most appointments: "
                                        + entry.getKey() + " (" + entry.getValue() + ")"
                        ),
                        () -> System.out.println("\nNo appointment data available.")
                );

        System.out.println("\nReport generated successfully.");
    }

    public void generateAsyncReport() {
        List<Appointment> appointments =
                hospitalService.getAppointmentsSnapshot();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        try {
            // Async task 1: calculate appointment statistics.
            CompletableFuture<String> statisticsFuture =
                    CompletableFuture.supplyAsync(() -> {
                        long total = appointments.size();
                        long booked = appointments.stream()
                                .filter(a -> a.status().equals("BOOKED"))
                                .count();
                        long cancelled = appointments.stream()
                                .filter(a -> a.status().equals("CANCELLED"))
                                .count();

                        return "Total appointments: " + total
                                + "\nBooked appointments: " + booked
                                + "\nCancelled appointments: " + cancelled;
                    }, executor);

            // Async task 2: calculate revenue.
            CompletableFuture<Double> revenueFuture =
                    CompletableFuture.supplyAsync(() ->
                            appointments.stream()
                                    .filter(a -> a.status().equals("BOOKED"))
                                    .mapToDouble(Appointment::fee)
                                    .sum(), executor
                    );

            // Combine the two asynchronous results.
            CompletableFuture<Void> reportFuture =
                    statisticsFuture.thenCombine(
                                    revenueFuture,
                                    (statistics, revenue) ->
                                            statistics + "\nTotal revenue: Rs." + revenue
                            )
                            .thenApply(String::strip)
                            .thenAccept(report -> {
                                System.out.println("\n========== ASYNC REPORT ==========");
                                System.out.println(report);
                                System.out.println("Async report generated successfully.");
                            });

            reportFuture.join();

            // Callable and Future demonstration.
            Callable<String> completionTask =
                    () -> "Callable task completed.";

            Future<String> future = executor.submit(completionTask);
            System.out.println(future.get());

        } catch (Exception e) {
            System.out.println("Unable to generate async report: " + e.getMessage());
        } finally {
            executor.shutdown();
        }
    }
}
