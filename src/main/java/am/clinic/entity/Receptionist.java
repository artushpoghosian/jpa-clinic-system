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
@Table(name = "receptionists")
@DiscriminatorValue("RECEPTIONIST")
@PrimaryKeyJoinColumn(name = "staff_id")
@Getter
@Setter
@NoArgsConstructor
public class Receptionist extends Staff {

    @Column(name = "desk_number", nullable = false)
    private String deskNumber;

    public Receptionist(String firstName, String lastName, String email, String phone,
                        Department department, String deskNumber) {
        super(firstName, lastName, email, phone, department);
        this.deskNumber = deskNumber;
    }

    @Override
    public String toString() {
        return "Receptionist " + getFullName() + " [Desk " + deskNumber + "]";
    }
}
