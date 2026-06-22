package am.clinic.repository;

import am.clinic.entity.Appointment;
import am.clinic.entity.AppointmentStatus;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class AppointmentQueries {

    public List<Appointment> findThisWeekForDoctor_JPQL(Long doctorId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            LocalDateTime weekStart = LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
            LocalDateTime weekEnd   = weekStart.plusWeeks(1);

            return em.createQuery(
                "SELECT a FROM Appointment a " +
                "JOIN FETCH a.patient " +
                "JOIN FETCH a.doctor " +
                "WHERE a.doctor.id = :doctorId " +
                "  AND a.scheduledAt >= :weekStart " +
                "  AND a.scheduledAt <  :weekEnd " +
                "  AND a.status = :status " +
                "ORDER BY a.scheduledAt",
                Appointment.class)
                .setParameter("doctorId",  doctorId)
                .setParameter("weekStart", weekStart)
                .setParameter("weekEnd",   weekEnd)
                .setParameter("status",    AppointmentStatus.SCHEDULED)
                .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Appointment> findThisWeekForDoctor_Criteria(Long doctorId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            CriteriaBuilder         cb   = em.getCriteriaBuilder();
            CriteriaQuery<Appointment> cq = cb.createQuery(Appointment.class);
            Root<Appointment>       root  = cq.from(Appointment.class);
            root.fetch("patient", JoinType.LEFT);
            root.fetch("doctor",  JoinType.LEFT);

            LocalDateTime weekStart = LocalDate.now().with(DayOfWeek.MONDAY).atStartOfDay();
            LocalDateTime weekEnd   = weekStart.plusWeeks(1);

            cq.select(root)
              .where(
                  cb.equal(root.get("doctor").get("id"), doctorId),
                  cb.greaterThanOrEqualTo(root.get("scheduledAt"), weekStart),
                  cb.lessThan(root.get("scheduledAt"), weekEnd),
                  cb.equal(root.get("status"), AppointmentStatus.SCHEDULED)
              )
              .orderBy(cb.asc(root.get("scheduledAt")));

            return em.createQuery(cq).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Object[]> countPerDepartment_JPQL() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT d.name, COUNT(a) " +
                "FROM Appointment a " +
                "JOIN a.doctor doc " +
                "JOIN doc.department d " +
                "GROUP BY d.id, d.name " +
                "ORDER BY COUNT(a) DESC",
                Object[].class)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
