
package vn.vingapfc.app.taskservice.repository;

import vn.vingapfc.app.taskservice.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskStatusRepository
        extends JpaRepository<TaskStatus, String> {

    List<TaskStatus> findAllByOrderBySortOrderAsc();
}
