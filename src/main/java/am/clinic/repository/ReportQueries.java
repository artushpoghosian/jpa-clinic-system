package am.clinic.repository;

import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class ReportQueries {

    @SuppressWarnings("unchecked")
    public List<Object[]> departmentAppointmentReport() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createNativeQuery(
                "SELECT " +
                "    d.name                                          AS department, " +
                "    COUNT(a.id)                                     AS total_appointments, " +
                "    FORMATDATETIME(MAX(a.scheduled_at), 'yyyy-MM-dd') AS last_appointment " +
                "FROM departments d " +
                "JOIN staff s        ON s.department_id = d.id " +
                "JOIN doctors doc    ON doc.staff_id = s.id " +
                "LEFT JOIN appointments a ON a.doctor_id = doc.staff_id " +
                "GROUP BY d.id, d.name " +
                "ORDER BY total_appointments DESC")
                .getResultList();
        } finally {
            em.close();
        }
    }
}
