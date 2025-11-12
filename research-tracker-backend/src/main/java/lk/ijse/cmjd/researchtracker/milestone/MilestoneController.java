package lk.ijse.cmjd.researchtracker.milestone;

import lombok.RequiredArgsConstructor;
import lk.ijse.cmjd.researchtracker.project.ProjectRepository;
import lk.ijse.cmjd.researchtracker.user.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/milestones")
@RequiredArgsConstructor
public class MilestoneController {

    private final MilestoneRepository repo;
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;

    // ✅ List milestones for a project
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getByProject(@PathVariable String projectId) {
        if (!projectRepo.existsById(projectId))
            return ResponseEntity.badRequest().body("Project not found");

        return ResponseEntity.ok(repo.findByProject_Id(projectId));
    }

    // ✅ Add milestone (ADMIN, PI, MEMBER)
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<?> create(@RequestBody Milestone m) {

        if (projectRepo.findById(m.getProject().getId()).isEmpty())
            return ResponseEntity.badRequest().body("Invalid Project ID");

        if (userRepo.findById(m.getCreatedBy().getId()).isEmpty())
            return ResponseEntity.badRequest().body("Invalid User ID");

        m.setId(UUID.randomUUID().toString());
        m.setCreatedAt(LocalDateTime.now());
        m.setCompleted(false);

        return ResponseEntity.ok(repo.save(m));
    }

    // ✅ Update entire milestone
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Milestone m) {
        if (!repo.existsById(id))
            return ResponseEntity.badRequest().body("Milestone not found");

        m.setId(id);
        return ResponseEntity.ok(repo.save(m));
    }

    // ✅ Mark milestone as completed
    @PatchMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<?> markCompleted(@PathVariable String id) {
        return repo.findById(id).map(ms -> {
            ms.setCompleted(true);
            repo.save(ms);
            return ResponseEntity.ok("Milestone marked completed");
        }).orElse(ResponseEntity.badRequest().body("Milestone not found"));
    }

    // ✅ Delete milestone (ADMIN only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        repo.deleteById(id);
        return ResponseEntity.ok("Milestone deleted");
    }
}
