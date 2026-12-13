
package vn.vingapfc.app.taskservice.controller;

import vn.vingapfc.app.taskservice.dto.TaskStatusResponse;
import vn.vingapfc.app.taskservice.service.StatusService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statuses")
public class StatusController {

    private final StatusService statusService;

    public StatusController(StatusService statusService) {
        this.statusService = statusService;
    }

    @GetMapping
    public List<TaskStatusResponse> listStatuses() {
        return statusService.listStatuses();
    }
}
