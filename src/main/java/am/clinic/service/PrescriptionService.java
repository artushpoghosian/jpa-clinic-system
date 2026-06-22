package am.clinic.service;

import am.clinic.entity.Prescription;

public interface PrescriptionService {

    Prescription createPrescription(Long appointmentId, String instructions, String... medicationNames);

    void addMedication(Long prescriptionId, String name, String dosage, String frequency);

    Prescription findById(Long id);
}
