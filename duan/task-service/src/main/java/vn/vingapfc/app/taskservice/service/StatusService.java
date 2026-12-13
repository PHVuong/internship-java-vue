
package vn.vingapfc.app.taskservice.service;

import vn.vingapfc.app.taskservice.dto.TaskStatusResponse;
import vn.vingapfc.app.taskservice.entity.TaskStatus;
import vn.vingapfc.app.taskservice.repository.TaskStatusRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class StatusService {

    private final TaskStatusRepository taskStatusRepository;

    public StatusService(
            TaskStatusRepository taskStatusRepository) {
        this.taskStatusRepository = taskStatusRepository;
    }

    public List<TaskStatusResponse> listStatuses() {
        return taskStatusRepository
                .findAllByOrderBySortOrderAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TaskStatusResponse toResponse(TaskStatus status) {
        return new TaskStatusResponse(
                status.getCode(),
                status.getLabel(),
                status.getSortOrder());
    }
}
