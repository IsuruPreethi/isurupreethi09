package lk.ijse.cmjd.researchtracker.document;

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
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentRepository repo;
    private final ProjectRepository projectRepo;
    private final UserRepository userRepo;

    // ✅ Get all documents for a project
    @GetMapping("/project/{projectId}")
    public ResponseEntity<?> getByProject(@PathVariable String projectId) {
        if (!projectRepo.existsById(projectId))
            return ResponseEntity.badRequest().body("Project not found");

        List<Document> docs = repo.findByProject_Id(projectId);
        return ResponseEntity.ok(docs);
    }

    // ✅ Upload a new document (PI or MEMBER)
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','PI','MEMBER')")
    public ResponseEntity<?> upload(@RequestBody Document d) {

        if (projectRepo.findById(d.getProject().getId()).isEmpty())
            return ResponseEntity.badRequest().body("Invalid Project ID");

        if (userRepo.findById(d.getUploadedBy().getId()).isEmpty())
            return ResponseEntity.badRequest().body("Invalid User ID");

        d.setId(UUID.randomUUID().toString());
        d.setUploadedAt(LocalDateTime.now());

        return ResponseEntity.ok(repo.save(d));
    }

    // ✅ Delete document (ADMIN or PI only)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','PI')")
    public ResponseEntity<?> delete(@PathVariable String id) {
        if (!repo.existsById(id))
            return ResponseEntity.badRequest().body("Document not found");

        repo.deleteById(id);
        return ResponseEntity.ok("Document deleted");
    }
}
