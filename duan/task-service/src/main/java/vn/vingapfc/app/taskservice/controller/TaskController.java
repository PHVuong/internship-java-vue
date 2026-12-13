
package vn.vingapfc.app.taskservice.controller;

import jakarta.validation.Valid;

import vn.vingapfc.app.taskservice.dto.TaskRequest;
import vn.vingapfc.app.taskservice.dto.TaskResponse;
import vn.vingapfc.app.taskservice.service.TaskService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects/{projectId}/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @GetMapping
    public List<TaskResponse> list(
            @PathVariable UUID projectId,
            @AuthenticationPrincipal Jwt jwt) {
        return taskService.list(
                ownerId(jwt),
                projectId);
    }

    @GetMapping("/{taskId}")
    public TaskResponse get(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt) {
        return taskService.get(
                ownerId(jwt),
                projectId,
                taskId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse create(
            @PathVariable UUID projectId,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return taskService.create(
                ownerId(jwt),
                projectId,
                request);
    }

    @PutMapping("/{taskId}")
    public TaskResponse update(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @Valid @RequestBody TaskRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        return taskService.update(
                ownerId(jwt),
                projectId,
                taskId,
                request);
    }

    @DeleteMapping("/{taskId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID projectId,
            @PathVariable UUID taskId,
            @AuthenticationPrincipal Jwt jwt) {
        taskService.delete(
                ownerId(jwt),
                projectId,
                taskId);
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
