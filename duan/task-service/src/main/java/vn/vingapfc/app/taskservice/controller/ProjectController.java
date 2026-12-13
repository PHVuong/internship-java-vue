
package vn.vingapfc.app.taskservice.controller;

import jakarta.validation.Valid;

import vn.vingapfc.app.taskservice.dto.ProjectRequest;
import vn.vingapfc.app.taskservice.dto.ProjectResponse;
import vn.vingapfc.app.taskservice.service.ProjectService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @GetMapping
    public ResponseEntity<List<ProjectResponse>> list(
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                projectService.list(ownerId(jwt)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProjectResponse> get(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        return ResponseEntity.ok(
                projectService.get(id, ownerId(jwt)));
    }

    @PostMapping
    public ResponseEntity<ProjectResponse> create(
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ProjectResponse response = projectService.create(
                request,
                ownerId(jwt));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProjectResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody ProjectRequest request,
            @AuthenticationPrincipal Jwt jwt) {
        ProjectResponse response = projectService.update(
                id,
                request,
                ownerId(jwt));

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID id,
            @AuthenticationPrincipal Jwt jwt) {
        projectService.delete(id, ownerId(jwt));

        return ResponseEntity.noContent().build();
    }

    private UUID ownerId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
