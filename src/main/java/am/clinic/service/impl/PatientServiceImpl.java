package am.clinic.service.impl;

import am.clinic.entity.MedicalRecord;
import am.clinic.entity.Patient;
import am.clinic.service.PatientService;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDate;
import java.util.List;

public class PatientServiceImpl implements PatientService {

    @Override
    public Patient admitPatient(String firstName, String lastName, String email,
                                LocalDate dateOfBirth, String bloodType, String allergies) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            MedicalRecord record = new MedicalRecord(bloodType, allergies);
            Patient patient = new Patient(firstName, lastName, email, dateOfBirth);
            patient.setMedicalRecord(record);
            em.persist(patient);
            tx.commit();
            return patient;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Patient findById(Long id) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.find(Patient.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Patient> findAll() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Patient p ORDER BY p.lastName, p.firstName", Patient.class)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
