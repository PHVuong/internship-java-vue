
package vn.vingapfc.app.taskservice.service;

import vn.vingapfc.app.taskservice.dto.ProjectRequest;
import vn.vingapfc.app.taskservice.dto.ProjectResponse;
import vn.vingapfc.app.taskservice.entity.Project;
import vn.vingapfc.app.taskservice.repository.ProjectRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class ProjectService {

    private final ProjectRepository projectRepository;

    public ProjectService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    public List<ProjectResponse> list(UUID ownerId) {

        return projectRepository
                .findAllByOwnerIdOrderByNameAscIdAsc(ownerId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ProjectResponse get(UUID id, UUID ownerId) {

        Project project = findOwnedProject(id, ownerId);

        return toResponse(project);
    }

    @Transactional
    public ProjectResponse create(
            ProjectRequest request,
            UUID ownerId) {
        Project project = new Project(
                ownerId,
                request.name().strip());

        Project savedProject = projectRepository.save(project);

        return toResponse(savedProject);
    }

    @Transactional
    public ProjectResponse update(
            UUID id,
            ProjectRequest request,
            UUID ownerId) {
        Project project = findOwnedProject(id, ownerId);

        project.setName(request.name().strip());

        Project updatedProject = projectRepository.save(project);

        return toResponse(updatedProject);
    }

    @Transactional
    public void delete(UUID id, UUID ownerId) {

        Project project = findOwnedProject(id, ownerId);

        projectRepository.delete(project);
    }

    private Project findOwnedProject(UUID id, UUID ownerId) {

        return projectRepository
                .findByIdAndOwnerId(id, ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy dự án"));
    }

    private ProjectResponse toResponse(Project project) {

        return new ProjectResponse(
                project.getId(),
                project.getName());
    }
}
