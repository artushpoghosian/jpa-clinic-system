package am.clinic.service.impl;

import am.clinic.entity.Appointment;
import am.clinic.entity.AppointmentStatus;
import am.clinic.entity.Doctor;
import am.clinic.entity.Patient;
import am.clinic.service.AppointmentService;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDateTime;
import java.util.List;

public class AppointmentServiceImpl implements AppointmentService {

    @Override
    public Appointment bookAppointment(Long patientId, Long doctorId,
                                       LocalDateTime scheduledAt, String reason) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Patient patient = em.find(Patient.class, patientId);
            Doctor  doctor  = em.find(Doctor.class, doctorId);
            if (patient == null) throw new IllegalArgumentException("Patient not found: " + patientId);
            if (doctor  == null) throw new IllegalArgumentException("Doctor not found: " + doctorId);

            Appointment appt = new Appointment(patient, doctor, scheduledAt, reason);
            em.persist(appt);
            tx.commit();
            System.out.println("  Booked: " + appt);
            return appt;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void cancelAppointment(Long appointmentId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Appointment appt = em.find(Appointment.class, appointmentId);
            if (appt == null) throw new IllegalArgumentException("Appointment not found: " + appointmentId);
            // Entity is managed — dirty-checking persists the status change at commit
            appt.setStatus(AppointmentStatus.CANCELLED);
            tx.commit();
            System.out.println("  Cancelled appointment #" + appointmentId);
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public void completeAppointment(Long appointmentId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Appointment appt = em.find(Appointment.class, appointmentId);
            if (appt == null) throw new IllegalArgumentException("Appointment not found: " + appointmentId);
            appt.setStatus(AppointmentStatus.COMPLETED);
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Appointment findById(Long id) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.find(Appointment.class, id);
        } finally {
            em.close();
        }
    }

    @Override
    public List<Appointment> findAll() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT a FROM Appointment a JOIN FETCH a.patient JOIN FETCH a.doctor " +
                "ORDER BY a.scheduledAt", Appointment.class)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
