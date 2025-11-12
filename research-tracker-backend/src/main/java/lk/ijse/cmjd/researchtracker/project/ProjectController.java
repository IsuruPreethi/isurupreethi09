package lk.ijse.cmjd.researchtracker.project;

import lk.ijse.cmjd.researchtracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
@RequiredArgsConstructor
public class ProjectController {

    private final ProjectRepository repo;
    private final UserRepository userRepo;

    // ✅ Get all projects
    @GetMapping
    public ResponseEntity<List<Project>> getAll() {
        List<Project> projects = repo.findAll();
        return ResponseEntity.ok(projects);
    }

    // ✅ Get single project by ID
    @GetMapping("/{id}")
    public ResponseEntity<?> getOne(@PathVariable String id) {
        Optional<Project> optionalProject = repo.findById(id);
        if (optionalProject.isPresent()) {
            return ResponseEntity.ok(optionalProject.get());
        } else {
            return ResponseEntity.badRequest().body("Project not found");
        }
    }

    // ✅ Create new project (ADMIN or PI)
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> create(@RequestBody Project p) {

        if (p.getPi() == null || userRepo.findById(p.getPi().getId()).isEmpty()) {
            return ResponseEntity.badRequest().body("Invalid PI user ID");
        }

        p.setId(UUID.randomUUID().toString());
        p.setStatus(Status.PLANNING);
        p.setCreatedAt(LocalDateTime.now());

        Project saved = repo.save(p);
        return ResponseEntity.ok(saved);
    }

    // ✅ Update entire project
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> update(@PathVariable String id, @RequestBody Project p) {
        if (!repo.existsById(id)) {
            return ResponseEntity.badRequest().body("Project not found");
        }

        p.setId(id);
        p.setUpdatedAt(LocalDateTime.now());
        Project updated = repo.save(p);
        return ResponseEntity.ok(updated);
    }

    // ✅ Update only status
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> updateStatus(@PathVariable String id, @RequestBody Status newStatus) {
        Optional<Project> optionalProject = repo.findById(id);
        if (optionalProject.isPresent()) {
            Project project = optionalProject.get();
            project.setStatus(newStatus);
            project.setUpdatedAt(LocalDateTime.now());
            repo.save(project);
            return ResponseEntity.ok("Status updated");
        } else {
            return ResponseEntity.badRequest().body("Project not found");
        }
    }

    // ✅ Delete project (ADMIN only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!repo.existsById(id)) {
            return ResponseEntity.badRequest().body("Project not found");
        }
        repo.deleteById(id);
        return ResponseEntity.ok("Project deleted");
    }

}
