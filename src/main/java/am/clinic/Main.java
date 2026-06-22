package am.clinic;

import am.clinic.entity.Appointment;
import am.clinic.repository.AppointmentQueries;
import am.clinic.repository.PatientQueries;
import am.clinic.repository.ReportQueries;
import am.clinic.service.AppointmentService;
import am.clinic.service.PatientService;
import am.clinic.service.PrescriptionService;
import am.clinic.service.impl.AppointmentServiceImpl;
import am.clinic.service.impl.PatientServiceImpl;
import am.clinic.service.impl.PrescriptionServiceImpl;
import am.clinic.util.EntityManagerUtil;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    public static void main(String[] args) {
        new DataSeeder().seed();

        AppointmentService  apptSvc = new AppointmentServiceImpl();
        PatientService      patSvc  = new PatientServiceImpl();
        PrescriptionService presSvc = new PrescriptionServiceImpl();
        AppointmentQueries apptQ    = new AppointmentQueries();
        PatientQueries     patQ     = new PatientQueries();
        ReportQueries      reportQ  = new ReportQueries();

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("""
                ╔═══════════════════════════════════════════════╗
                ║               JPA Clinic System               ║
                ╠═══════════════════════════════════════════════╣
                ║  1. Book appointment                          ║
                ║  2. Cancel appointment                        ║
                ║  3. Create prescription                       ║
                ║  4. List all appointments                     ║
                ║  5. This week's appointments for doctor       ║
                ║     (JPQL vs Criteria API — compare both)     ║
                ║  6. Patients with no prescriptions            ║
                ║     (JPQL vs Criteria API — compare both)     ║
                ║  7. Department report (native SQL)            ║
                ║  8. Appointment count per department (JPQL)   ║
                ║  9. List all patients                         ║
                ║  0. Exit                                      ║
                ╚═══════════════════════════════════════════════╝
                Choice: """);

            String choice = scanner.nextLine().trim();
            System.out.println();

            switch (choice) {
                case "1" -> bookFlow(scanner, apptSvc, patSvc);
                case "2" -> cancelFlow(scanner, apptSvc);
                case "3" -> prescriptionFlow(scanner, presSvc);
                case "4" -> listAllAppointments(apptSvc);
                case "5" -> thisWeekFlow(scanner, apptQ);
                case "6" -> noPrescriptionsFlow(patQ);
                case "7" -> departmentReport(reportQ);
                case "8" -> deptCountJPQL(apptQ);
                case "9" -> listPatients(patSvc);
                case "0" -> running = false;
                default  -> System.out.println("Invalid choice, try again.\n");
            }
        }

        EntityManagerUtil.close();
        System.out.println("Goodbye.");
    }

    private static void bookFlow(Scanner sc, AppointmentService apptSvc, PatientService patSvc) {
        try {
            System.out.print("Patient ID: ");   long patId  = Long.parseLong(sc.nextLine().trim());
            System.out.print("Doctor ID: ");    long docId  = Long.parseLong(sc.nextLine().trim());
            System.out.print("Date/time (yyyy-MM-dd HH:mm): ");
            LocalDateTime dt = LocalDateTime.parse(sc.nextLine().trim(), FMT);
            System.out.print("Reason: ");       String reason = sc.nextLine().trim();
            apptSvc.bookAppointment(patId, docId, dt, reason);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void cancelFlow(Scanner sc, AppointmentService apptSvc) {
        try {
            System.out.print("Appointment ID to cancel: ");
            apptSvc.cancelAppointment(Long.parseLong(sc.nextLine().trim()));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void prescriptionFlow(Scanner sc, PrescriptionService presSvc) {
        try {
            System.out.print("Appointment ID: ");    long apptId = Long.parseLong(sc.nextLine().trim());
            System.out.print("Instructions: ");      String instr = sc.nextLine().trim();
            System.out.print("Medication names (comma-separated): ");
            String[] meds = sc.nextLine().trim().split(",");
            presSvc.createPrescription(apptId, instr, meds);
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void listAllAppointments(AppointmentService apptSvc) {
        List<Appointment> list = apptSvc.findAll();
        System.out.printf("%-4s %-20s %-20s %-20s %-10s%n",
            "ID", "Patient", "Doctor", "Date/Time", "Status");
        System.out.println("-".repeat(80));
        for (Appointment a : list) {
            System.out.printf("%-4d %-20s %-20s %-20s %-10s%n",
                a.getId(),
                a.getPatient().getFullName(),
                "Dr. " + a.getDoctor().getFullName(),
                a.getScheduledAt().format(FMT),
                a.getStatus());
        }
        System.out.println();
    }

    private static void thisWeekFlow(Scanner sc, AppointmentQueries apptQ) {
        try {
            System.out.print("Doctor ID: ");
            long docId = Long.parseLong(sc.nextLine().trim());

            System.out.println("\n--- JPQL result ---");
            printAppointments(apptQ.findThisWeekForDoctor_JPQL(docId));

            System.out.println("\n--- Criteria API result (same query) ---");
            printAppointments(apptQ.findThisWeekForDoctor_Criteria(docId));
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
        System.out.println();
    }

    private static void noPrescriptionsFlow(PatientQueries patQ) {
        System.out.println("--- JPQL result ---");
        patQ.findWithNoPrescriptions_JPQL().forEach(p ->
            System.out.println("  " + p));

        System.out.println("\n--- Criteria API result (same query) ---");
        patQ.findWithNoPrescriptions_Criteria().forEach(p ->
            System.out.println("  " + p));
        System.out.println();
    }

    private static void departmentReport(ReportQueries reportQ) {
        System.out.println("Native SQL — uses H2-specific FORMATDATETIME():");
        System.out.printf("%-20s %-12s %-15s%n", "Department", "Appointments", "Last Appointment");
        System.out.println("-".repeat(50));
        for (Object[] row : reportQ.departmentAppointmentReport()) {
            System.out.printf("%-20s %-12s %-15s%n", row[0], row[1], row[2] != null ? row[2] : "none");
        }
        System.out.println();
    }

    private static void deptCountJPQL(AppointmentQueries apptQ) {
        System.out.printf("%-20s %-10s%n", "Department", "Count");
        System.out.println("-".repeat(32));
        for (Object[] row : apptQ.countPerDepartment_JPQL()) {
            System.out.printf("%-20s %-10s%n", row[0], row[1]);
        }
        System.out.println();
    }

    private static void listPatients(PatientService patSvc) {
        patSvc.findAll().forEach(p -> System.out.println("  " + p));
        System.out.println();
    }

    private static void printAppointments(List<Appointment> list) {
        if (list.isEmpty()) {
            System.out.println("  (none)");
            return;
        }
        list.forEach(a -> System.out.printf("  #%-3d %s  — Dr. %s  [%s]%n",
            a.getId(), a.getScheduledAt().format(FMT),
            a.getDoctor().getFullName(), a.getStatus()));
    }
}
