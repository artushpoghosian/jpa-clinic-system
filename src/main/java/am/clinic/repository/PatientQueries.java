package am.clinic.repository;

import am.clinic.entity.Patient;
import am.clinic.entity.Prescription;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;

import java.util.List;

public class PatientQueries {

    public List<Patient> findWithNoPrescriptions_JPQL() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT p FROM Patient p " +
                "WHERE NOT EXISTS (" +
                "  SELECT pr FROM Prescription pr " +
                "  WHERE pr.appointment.patient = p" +
                ")",
                Patient.class)
                .getResultList();
        } finally {
            em.close();
        }
    }

    public List<Patient> findWithNoPrescriptions_Criteria() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            CriteriaBuilder    cb         = em.getCriteriaBuilder();
            CriteriaQuery<Patient> cq     = cb.createQuery(Patient.class);
            Root<Patient>      patRoot    = cq.from(Patient.class);

            Subquery<Prescription> sub    = cq.subquery(Prescription.class);
            Root<Prescription>     presRoot = sub.from(Prescription.class);
            sub.select(presRoot)
               .where(cb.equal(
                   presRoot.get("appointment").get("patient"), patRoot));

            cq.select(patRoot)
              .distinct(true)
              .where(cb.not(cb.exists(sub)));

            return em.createQuery(cq).getResultList();
        } finally {
            em.close();
        }
    }

    public List<Patient> findAll() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT p FROM Patient p ORDER BY p.lastName", Patient.class)
                .getResultList();
        } finally {
            em.close();
        }
    }
}
