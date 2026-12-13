
package vn.vingapfc.app.taskservice.repository;

import vn.vingapfc.app.taskservice.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    List<Task> findAllByProject_IdAndProject_OwnerIdOrderByTitleAscIdAsc(
            UUID projectId,
            UUID ownerId);

    Optional<Task> findByIdAndProject_IdAndProject_OwnerId(
            UUID id,
            UUID projectId,
            UUID ownerId);
}
