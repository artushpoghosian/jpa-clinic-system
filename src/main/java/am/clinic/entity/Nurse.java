package am.clinic.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "nurses")
@DiscriminatorValue("NURSE")
@PrimaryKeyJoinColumn(name = "staff_id")
@Getter
@Setter
@NoArgsConstructor
public class Nurse extends Staff {

    @Column(nullable = false)
    private String ward;

    public Nurse(String firstName, String lastName, String email, String phone,
                 Department department, String ward) {
        super(firstName, lastName, email, phone, department);
        this.ward = ward;
    }

    @Override
    public String toString() {
        return "Nurse " + getFullName() + " [" + ward + " ward]";
    }
}
