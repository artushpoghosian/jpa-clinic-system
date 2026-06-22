package am.clinic.service;

import am.clinic.entity.Department;
import am.clinic.entity.Doctor;
import am.clinic.entity.Nurse;
import am.clinic.entity.Receptionist;
import java.util.List;

public interface DepartmentService {

    Department createDepartment(String name, String location);

    Doctor addDoctor(String firstName, String lastName, String email, String phone,
                     String specialization, String licenseNumber, Long departmentId);

    Nurse addNurse(String firstName, String lastName, String email, String phone,
                   String ward, Long departmentId);

    Receptionist addReceptionist(String firstName, String lastName, String email, String phone,
                                 String deskNumber, Long departmentId);

    List<Department> findAll();
}
