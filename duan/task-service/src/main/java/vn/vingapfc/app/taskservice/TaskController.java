package vn.vingapfc.app.taskservice;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.RowMapper;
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
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private static final RowMapper<Task> TASK_MAPPER = (rs, rowNum) -> new Task(
            rs.getObject("id", UUID.class),
            rs.getObject("project_id", UUID.class),
            rs.getString("title"),
            rs.getString("description"),
            rs.getString("status_code"));

    private final JdbcClient db;

    public TaskController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping
    public List<Task> list(@PathVariable UUID projectId, @AuthenticationPrincipal Jwt jwt) {
        UUID ownerId = ownerId(jwt);
        requireOwnedProject(projectId, ownerId);

        return db.sql("""
                SELECT t.id, t.project_id, t.title, t.description, t.status_code
                FROM tasks t
                JOIN projects p ON p.id = t.project_id
                WHERE p.id = :projectId AND p.owner_id = :ownerId
                ORDER BY t.title, t.id
                """)
                .param("projectId", projectId)
                .param("ownerId", ownerId)
                .query(TASK_MAPPER)
                .list();
    }

    @GetMapping("/{taskId}")
    public Task get(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        return db.sql("""
                SELECT t.id, t.project_id, t.title, t.description, t.status_code
                FROM tasks t
                JOIN projects p ON p.id = t.project_id
                WHERE t.id = :taskId AND p.id = :projectId AND p.owner_id = :ownerId
                """)
                .param("taskId", taskId)
                .param("projectId", projectId)
                .param("ownerId", ownerId(jwt))
                .query(TASK_MAPPER)
                .optional()
                .orElseThrow(TaskController::taskNotFound);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(
            @PathVariable UUID projectId,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        requireValidStatus(request.statusCode());

        Task task = taskFrom(UUID.randomUUID(), projectId, request);
        int inserted = db.sql("""
                INSERT INTO tasks (id, project_id, title, description, status_code)
                SELECT :taskId, p.id, :title, :description, :statusCode
                FROM projects p
                WHERE p.id = :projectId AND p.owner_id = :ownerId
                """)
                .param("taskId", task.id())
                .param("projectId", task.projectId())
                .param("title", task.title())
                .param("description", task.description())
                .param("statusCode", task.statusCode())
                .param("ownerId", ownerId(jwt))
                .update();

        if (inserted == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy dự án");
        }

        return task;
    }

    @PutMapping("/{taskId}")
    public Task update(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal Jwt jwt
    ) {
        requireValidStatus(request.statusCode());

        Task task = taskFrom(taskId, projectId, request);
        int updated = db.sql("""
                UPDATE tasks
                SET title = :title, description = :description, status_code = :statusCode
                WHERE id = :taskId AND project_id = :projectId
                  AND EXISTS (
                      SELECT 1 FROM projects
                      WHERE id = :projectId AND owner_id = :ownerId
                  )
                """)
                .param("taskId", task.id())
                .param("projectId", task.projectId())
                .param("title", task.title())
                .param("description", task.description())
                .param("statusCode", task.statusCode())
                .param("ownerId", ownerId(jwt))
                .update();

        if (updated == 0) {
            throw taskNotFound();
        }

        return task;
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt
    ) {
        int deleted = db.sql("""
                DELETE FROM tasks
                WHERE id = :taskId AND project_id = :projectId
                  AND EXISTS (
                      SELECT 1 FROM projects
                      WHERE id = :projectId AND owner_id = :ownerId
                  )
                """)
                .param("taskId", taskId)
                .param("projectId", projectId)
                .param("ownerId", ownerId(jwt))
                .update();

        if (deleted == 0) {
            throw taskNotFound();
        }
    }

    private void requireOwnedProject(UUID projectId, UUID ownerId) {
        db.sql("""
                SELECT id FROM projects
                WHERE id = :projectId AND owner_id = :ownerId
                """)
                .param("projectId", projectId)
                .param("ownerId", ownerId)
                .query(UUID.class)
                .optional()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy dự án"));
    }

    private void requireValidStatus(String statusCode) {
        db.sql("SELECT code FROM task_statuses WHERE code = :code")
                .param("code", statusCode)
                .query(String.class)
                .optional()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Trạng thái công việc không hợp lệ"));
    }

    private static Task taskFrom(UUID id, UUID projectId, TaskRequest request) {
        String description = request.description() == null ? "" : request.description().strip();
        return new Task(id, projectId, request.title().strip(), description, request.statusCode());
    }

    private static UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }

    private static ResponseStatusException taskNotFound() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy công việc");
    }

    public record TaskRequest(
            @NotBlank @Size(max = 120) String title,
            @Size(max = 1000) String description,
            @NotBlank @Size(max = 20) String statusCode
    ) {}

    public record Task(
            UUID id,
            UUID projectId,
            String title,
            String description,
            String statusCode
    ) {}
}