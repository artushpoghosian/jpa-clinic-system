package am.clinic.service.impl;

import am.clinic.entity.Department;
import am.clinic.entity.Doctor;
import am.clinic.entity.Nurse;
import am.clinic.entity.Receptionist;
import am.clinic.service.DepartmentService;
import am.clinic.util.EntityManagerUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

public class DepartmentServiceImpl implements DepartmentService {

    @Override
    public Department createDepartment(String name, String location) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Department dept = new Department(name, location);
            em.persist(dept);
            tx.commit();
            return dept;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Doctor addDoctor(String firstName, String lastName, String email, String phone,
                            String specialization, String licenseNumber, Long departmentId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Department dept = em.find(Department.class, departmentId);
            if (dept == null) throw new IllegalArgumentException("Department not found: " + departmentId);
            Doctor doctor = new Doctor(firstName, lastName, email, phone, dept, specialization, licenseNumber);
            em.persist(doctor);
            tx.commit();
            return doctor;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Nurse addNurse(String firstName, String lastName, String email, String phone,
                          String ward, Long departmentId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Department dept = em.find(Department.class, departmentId);
            if (dept == null) throw new IllegalArgumentException("Department not found: " + departmentId);
            Nurse nurse = new Nurse(firstName, lastName, email, phone, dept, ward);
            em.persist(nurse);
            tx.commit();
            return nurse;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public Receptionist addReceptionist(String firstName, String lastName, String email, String phone,
                                        String deskNumber, Long departmentId) {
        EntityManager em = EntityManagerUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Department dept = em.find(Department.class, departmentId);
            if (dept == null) throw new IllegalArgumentException("Department not found: " + departmentId);
            Receptionist r = new Receptionist(firstName, lastName, email, phone, dept, deskNumber);
            em.persist(r);
            tx.commit();
            return r;
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    @Override
    public List<Department> findAll() {
        EntityManager em = EntityManagerUtil.getEntityManager();
        try {
            return em.createQuery("SELECT d FROM Department d ORDER BY d.name", Department.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}
