package am.clinic.service.impl;

import am.clinic.entity.Appointment;
import am.clinic.entity.Medication;
import am.clinic.entity.Prescription;
import am.clinic.service.PrescriptionService;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

public class PrescriptionServiceImpl implements PrescriptionService {

    @Override
    public Prescription createPrescription(Long appointmentId, String instructions,
                                           String... medicationNames) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Appointment appt = em.find(Appointment.class, appointmentId);
            if (appt == null) throw new IllegalArgumentException("Appointment not found: " + appointmentId);

            Prescription prescription = new Prescription(appt, instructions);

            for (String medName : medicationNames) {
                Medication med = new Medication(medName.trim(), "standard", "as directed");
                em.persist(med);
                prescription.addMedication(med);
            }

            em.persist(prescription);
            tx.commit();
            System.out.println("  Created: " + prescription);
            return prescription;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void addMedication(Long prescriptionId, String name, String dosage, String frequency) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Prescription prescription = em.find(Prescription.class, prescriptionId);
            if (prescription == null)
                throw new IllegalArgumentException("Prescription not found: " + prescriptionId);

            Medication med = new Medication(name, dosage, frequency);
            em.persist(med);
            prescription.addMedication(med);
            tx.commit();
            System.out.println("  Added medication: " + med + " to prescription #" + prescriptionId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Prescription findById(Long id) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Prescription p LEFT JOIN FETCH p.medications WHERE p.id = :id",
                Prescription.class)
                .setParameter("id", id)
                .getSingleResult();
        } finally {
            em.close();
        }
    }
}
