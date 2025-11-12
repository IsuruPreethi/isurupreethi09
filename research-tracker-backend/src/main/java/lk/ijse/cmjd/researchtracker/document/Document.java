package lk.ijse.cmjd.researchtracker.document;

import jakarta.persistence.*;
import lk.ijse.cmjd.researchtracker.project.Project;
import lk.ijse.cmjd.researchtracker.user.User;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
public class Document {

    @Id
    private String id;

    @ManyToOne
    private Project project;

    private String title;

    @Column(length = 1000)
    private String description;

    private String urlOrPath;

    @ManyToOne
    private User uploadedBy;

    private LocalDateTime uploadedAt;
}
