package am.clinic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@Table(name = "medical_records")
@Getter
@Setter
@NoArgsConstructor
public class MedicalRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(mappedBy = "medicalRecord")
    private Patient patient;

    @Column(name = "blood_type")
    private String bloodType;

    private String allergies;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Column(name = "created_at")
    private LocalDate createdAt;

    public MedicalRecord(String bloodType, String allergies) {
        this.bloodType = bloodType;
        this.allergies = allergies;
        this.createdAt = LocalDate.now();
    }

    @Override
    public String toString() {
        return "MedicalRecord{bloodType='" + bloodType + "', allergies='" + allergies + "'}";
    }
}
