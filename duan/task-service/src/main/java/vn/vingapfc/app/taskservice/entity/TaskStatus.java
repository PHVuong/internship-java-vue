
package vn.vingapfc.app.taskservice.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "task_statuses")
public class TaskStatus {

    @Id
    @Column(length = 20)
    private String code;

    @Column(nullable = false, length = 50)
    private String label;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    public TaskStatus() {
    }

    public TaskStatus(String code, String label, int sortOrder) {
        this.code = code;
        this.label = label;
        this.sortOrder = sortOrder;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public void setSortOrder(int sortOrder) {
        this.sortOrder = sortOrder;
    }
}
