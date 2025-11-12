package lk.ijse.cmjd.researchtracker.user;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class User {

    @Id
    private String id;

    @Column(unique = true, nullable = false)
    private String username;

    private String password;

    private String fullName;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private LocalDateTime createdAt;
}
