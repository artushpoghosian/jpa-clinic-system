package am.clinic.service;

import am.clinic.entity.Patient;
import java.time.LocalDate;
import java.util.List;

public interface PatientService {

    Patient admitPatient(String firstName, String lastName, String email,
                         LocalDate dateOfBirth, String bloodType, String allergies);

    Patient findById(Long id);

    List<Patient> findAll();
}
