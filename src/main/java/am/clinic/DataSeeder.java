package am.clinic;

import am.clinic.entity.Department;
import am.clinic.entity.Doctor;
import am.clinic.service.AppointmentService;
import am.clinic.service.DepartmentService;
import am.clinic.service.PatientService;
import am.clinic.service.PrescriptionService;
import am.clinic.service.impl.AppointmentServiceImpl;
import am.clinic.service.impl.DepartmentServiceImpl;
import am.clinic.service.impl.PatientServiceImpl;
import am.clinic.service.impl.PrescriptionServiceImpl;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;

public class DataSeeder {

    private final DepartmentService   deptSvc    = new DepartmentServiceImpl();
    private final PatientService      patientSvc = new PatientServiceImpl();
    private final AppointmentService  apptSvc    = new AppointmentServiceImpl();
    private final PrescriptionService presSvc    = new PrescriptionServiceImpl();

    public void seed() {
        System.out.println("\n=== Seeding data ===");

        Department cardiology  = deptSvc.createDepartment("Cardiology", "Building A, Floor 2");
        Department pediatrics  = deptSvc.createDepartment("Pediatrics", "Building B, Floor 1");
        Department neurology   = deptSvc.createDepartment("Neurology",  "Building A, Floor 3");

        Doctor drAra   = deptSvc.addDoctor("Ara",   "Grigoryan",  "ara.grigoryan@clinic.am",   "+374 11 111 001", "Cardiology",    "LIC-001", cardiology.getId());
        Doctor drMari  = deptSvc.addDoctor("Mari",  "Petrosyan",  "mari.petrosyan@clinic.am",  "+374 11 111 002", "Pediatrics",    "LIC-002", pediatrics.getId());
        Doctor drSaren = deptSvc.addDoctor("Saren", "Hakobyan",   "saren.hakobyan@clinic.am",  "+374 11 111 003", "Neurology",     "LIC-003", neurology.getId());
        Doctor drAnna  = deptSvc.addDoctor("Anna",  "Vardanyan",  "anna.vardanyan@clinic.am",  "+374 11 111 004", "Cardiology",    "LIC-004", cardiology.getId());

        deptSvc.addNurse("Narine", "Avetisyan", "narine@clinic.am", "+374 11 222 001", "ICU",        cardiology.getId());
        deptSvc.addNurse("Ani",    "Sargsyan",  "ani@clinic.am",    "+374 11 222 002", "Pediatrics", pediatrics.getId());
        deptSvc.addReceptionist("Lilit", "Karapetyan", "lilit@clinic.am", "+374 11 333 001", "Desk 1", cardiology.getId());

        Long p1 = patientSvc.admitPatient("Armen",  "Vardanyan",  "armen.v@mail.am",  LocalDate.of(1985,  3, 12), "A+", "None").getId();
        Long p2 = patientSvc.admitPatient("Gohar",  "Simonyan",   "gohar.s@mail.am",  LocalDate.of(1990,  7, 22), "O-", "Penicillin").getId();
        Long p3 = patientSvc.admitPatient("Tigran", "Mkrtchyan",  "tigran.m@mail.am", LocalDate.of(1978, 11,  5), "B+", "None").getId();
        Long p4 = patientSvc.admitPatient("Lusine", "Ghazaryan",  "lusine.g@mail.am", LocalDate.of(2001,  1, 30), "AB+","Aspirin").getId();
        Long p5 = patientSvc.admitPatient("Davit",  "Abrahamyan", "davit.a@mail.am",  LocalDate.of(1965,  6, 18), "A-", "None").getId();

        LocalDateTime thisMonday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atTime(9, 0);

        Long appt1 = apptSvc.bookAppointment(p1, drAra.getId(),   thisMonday.plusDays(1).withHour(10), "Chest pain follow-up").getId();
        Long appt2 = apptSvc.bookAppointment(p2, drMari.getId(),  thisMonday.plusDays(1).withHour(11), "Child vaccination").getId();
        Long appt3 = apptSvc.bookAppointment(p3, drSaren.getId(), thisMonday.plusDays(2).withHour(14), "Migraine assessment").getId();
        Long appt4 = apptSvc.bookAppointment(p4, drAra.getId(),   thisMonday.plusDays(3).withHour(9),  "ECG reading").getId();
        Long appt5 = apptSvc.bookAppointment(p5, drAnna.getId(),  thisMonday.plusDays(4).withHour(15), "Hypertension check").getId();
        Long appt6 = apptSvc.bookAppointment(p1, drAnna.getId(),  thisMonday.plusDays(7).withHour(10), "Next week follow-up").getId();
        Long appt7 = apptSvc.bookAppointment(p3, drAra.getId(),   thisMonday.plusDays(8).withHour(13), "Next week cardio").getId();

        presSvc.createPrescription(appt1, "Take with food", "Aspirin 100mg", "Lisinopril 10mg");
        presSvc.createPrescription(appt2, "Shake well before use", "Amoxicillin 250mg");
        presSvc.addMedication(presSvc.findById(
            presSvc.createPrescription(appt3, "Once at bedtime").getId()).getId(),
            "Sumatriptan", "50mg", "At onset of migraine");

        apptSvc.completeAppointment(appt1);
        apptSvc.completeAppointment(appt2);

        System.out.println("=== Seeding complete ===\n");
    }
}
