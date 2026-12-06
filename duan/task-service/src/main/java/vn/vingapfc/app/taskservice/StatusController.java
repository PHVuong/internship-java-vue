package vn.vingapfc.app.taskservice;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/statuses")
public class StatusController {

    private final JdbcClient db;

    public StatusController(JdbcClient db) {
        this.db = db;
    }

    @GetMapping
    public List<TaskStatus> listStatuses() {
        return db.sql("""
                SELECT code, label, sort_order
                FROM task_statuses
                ORDER BY sort_order
                """)
                .query((rs, rowNum) -> new TaskStatus(
                        rs.getString("code"),
                        rs.getString("label"),
                        rs.getInt("sort_order")))
                .list();
    }

    public record TaskStatus(String code, String label, int sortOrder) {}
}