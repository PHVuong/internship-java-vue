package vn.vingapfc.app.taskservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final JdbcClient db;

    public ProjectController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping
    public List<Project> list(@AuthenticationPrincipal Jwt jwt) {
        return db.sql("""
                SELECT id, name FROM projects
                WHERE owner_id = :ownerId
                ORDER BY name, id
                """)
                .param("ownerId", ownerId(jwt))
                .query(Project.class)
                .list();
    }

    @GetMapping("/{id}")
    public Project get(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        return db.sql("""
                SELECT id, name FROM projects
                WHERE id = :id AND owner_id = :ownerId
                """)
                .param("id", id)
                .param("ownerId", ownerId(jwt))
                .query(Project.class)
                .optional()
                .orElseThrow(ProjectController::projectNotFound);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Project create(
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        UUID id = UUID.randomUUID();
        String name = request.name().strip();

        db.sql("""
                INSERT INTO projects (id, owner_id, name)
                VALUES (:id, :ownerId, :name)
                """)
                .param("id", id)
                .param("ownerId", ownerId(jwt))
                .param("name", name)
                .update();

        return new Project(id, name);
    }

    @PutMapping("/{id}")
    public Project update(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        String name = request.name().strip();
        int updated = db.sql("""
                UPDATE projects SET name = :name
                WHERE id = :id AND owner_id = :ownerId
                """)
                .param("name", name)
                .param("id", id)
                .param("ownerId", ownerId(jwt))
                .update();

        if (updated == 0) {
            throw projectNotFound();
        }

        return new Project(id, name);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id, @AuthenticationPrincipal Jwt jwt) {
        int deleted = db.sql("""
                DELETE FROM projects
                WHERE id = :id AND owner_id = :ownerId
                """)
                .param("id", id)
                .param("ownerId", ownerId(jwt))
                .update();

        if (deleted == 0) {
            throw projectNotFound();
        }
    }

    private static UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static ResponseStatusException projectNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dự án");
    }

    public record ProjectRequest(@NotBlank @Size(max = 100) String name) {}

    public record Project(UUID id, String name) {}
}