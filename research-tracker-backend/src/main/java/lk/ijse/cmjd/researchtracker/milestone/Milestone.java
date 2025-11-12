package lk.ijse.cmjd.researchtracker.milestone;

import jakarta.persistence.*;
import lk.ijse.cmjd.researchtracker.project.Project;
import lk.ijse.cmjd.researchtracker.user.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Milestone {

    @Id
    private String id;

    @ManyToOne
    private Project project;

    private String title;

    @Column(length = 1000)
    private String description;

    private LocalDate dueDate;

    private boolean isCompleted;

    @ManyToOne
    private User createdBy;

    private LocalDateTime createdAt;
}
