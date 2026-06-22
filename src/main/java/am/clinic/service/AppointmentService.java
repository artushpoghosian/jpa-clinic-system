package am.clinic.service;

import am.clinic.entity.Appointment;
import java.time.LocalDateTime;
import java.util.List;

public interface AppointmentService {

    Appointment bookAppointment(Long patientId, Long doctorId,
                                LocalDateTime scheduledAt, String reason);

    void cancelAppointment(Long appointmentId);

    void completeAppointment(Long appointmentId);

    Appointment findById(Long id);

    List<Appointment> findAll();
}
