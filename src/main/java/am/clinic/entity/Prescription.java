package am.clinic.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
public class Prescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "appointment_id", nullable = false)
    private Appointment appointment;

    private String instructions;

    @Column(name = "issued_on")
    private LocalDate issuedOn;

    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "prescription_medications",
        joinColumns        = @JoinColumn(name = "prescription_id"),
        inverseJoinColumns = @JoinColumn(name = "medication_id")
    )
    private Set<Medication> medications = new HashSet<>();

    public Prescription(Appointment appointment, String instructions) {
        this.appointment = appointment;
        this.instructions = instructions;
        this.issuedOn = LocalDate.now();
    }

    public void addMedication(Medication medication) {
        medications.add(medication);
        medication.getPrescriptions().add(this);
    }

    public void removeMedication(Medication medication) {
        medications.remove(medication);
        medication.getPrescriptions().remove(this);
    }

    @Override
    public String toString() {
        return "Prescription{id=" + id + ", medications=" + medications.size() + ", issued=" + issuedOn + "}";
    }
}
