
package vn.vingapfc.app.taskservice.service;

import vn.vingapfc.app.taskservice.dto.TaskRequest;
import vn.vingapfc.app.taskservice.dto.TaskResponse;
import vn.vingapfc.app.taskservice.entity.Project;
import vn.vingapfc.app.taskservice.entity.Task;
import vn.vingapfc.app.taskservice.entity.TaskStatus;
import vn.vingapfc.app.taskservice.repository.ProjectRepository;
import vn.vingapfc.app.taskservice.repository.TaskRepository;
import vn.vingapfc.app.taskservice.repository.TaskStatusRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class TaskService {

        private final TaskRepository taskRepository;
        private final ProjectRepository projectRepository;
        private final TaskStatusRepository taskStatusRepository;

        public TaskService(
                        TaskRepository taskRepository,
                        ProjectRepository projectRepository,
                        TaskStatusRepository taskStatusRepository) {
                this.taskRepository = taskRepository;
                this.projectRepository = projectRepository;
                this.taskStatusRepository = taskStatusRepository;
        }

        @Transactional(readOnly = true)
        public List<TaskResponse> list(
                        UUID ownerId,
                        UUID projectId) {
                requireOwnedProject(ownerId, projectId);

                return taskRepository
                                .findAllByProject_IdAndProject_OwnerIdOrderByTitleAscIdAsc(
                                                projectId,
                                                ownerId)
                                .stream()
                                .map(this::toResponse)
                                .toList();
        }

        @Transactional(readOnly = true)
        public TaskResponse get(
                        UUID ownerId,
                        UUID projectId,
                        UUID taskId) {
                Task task = requireOwnedTask(
                                ownerId,
                                projectId,
                                taskId);

                return toResponse(task);
        }

        public TaskResponse create(
                        UUID ownerId,
                        UUID projectId,
                        TaskRequest request) {
                TaskStatus status = requireValidStatus(
                                request.statusCode());

                Project project = requireOwnedProject(
                                ownerId,
                                projectId);

                Task task = new Task(
                                project,
                                request.title().strip(),
                                normalizeDescription(request.description()),
                                status);

                Task savedTask = taskRepository.save(task);

                return toResponse(savedTask);
        }

        public TaskResponse update(
                        UUID ownerId,
                        UUID projectId,
                        UUID taskId,
                        TaskRequest request) {
                TaskStatus status = requireValidStatus(
                                request.statusCode());

                Task task = requireOwnedTask(
                                ownerId,
                                projectId,
                                taskId);

                task.setTitle(request.title().strip());
                task.setDescription(
                                normalizeDescription(request.description()));
                task.setStatus(status);

                Task savedTask = taskRepository.save(task);

                return toResponse(savedTask);
        }

        public void delete(
                        UUID ownerId,
                        UUID projectId,
                        UUID taskId) {
                Task task = requireOwnedTask(
                                ownerId,
                                projectId,
                                taskId);

                taskRepository.delete(task);
        }

        private Project requireOwnedProject(
                        UUID ownerId,
                        UUID projectId) {
                return projectRepository
                                .findByIdAndOwnerId(projectId, ownerId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Không tìm thấy dự án"));
        }

        private Task requireOwnedTask(
                        UUID ownerId,
                        UUID projectId,
                        UUID taskId) {
                return taskRepository
                                .findByIdAndProject_IdAndProject_OwnerId(
                                                taskId,
                                                projectId,
                                                ownerId)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND,
                                                "Không tìm thấy công việc"));
        }

        private TaskStatus requireValidStatus(
                        String statusCode) {
                return taskStatusRepository
                                .findById(statusCode)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.BAD_REQUEST,
                                                "Trạng thái công việc không hợp lệ"));
        }

        private String normalizeDescription(
                        String description) {
                return description == null
                                ? ""
                                : description.strip();
        }

        private TaskResponse toResponse(Task task) {
                return new TaskResponse(
                                task.getId(),
                                task.getProject().getId(),
                                task.getTitle(),
                                task.getDescription(),
                                task.getStatus().getCode());
        }
}
