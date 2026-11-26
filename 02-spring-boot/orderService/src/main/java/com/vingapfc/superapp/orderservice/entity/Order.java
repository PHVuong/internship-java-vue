package com.vingapfc.superapp.orderservice.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_name", nullable = false, columnDefinition = "NVARCHAR(255)")
    private String customerName;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount = 0.0;

    // mappedBy = "order": trỏ tới thuộc tính "order" bên phía OrderItem (bên giữ
    // khóa ngoại).
    // cascade = CascadeType.ALL: khi lưu/xóa Order thì tự động lưu/xóa các
    // OrderItem liên quan.
    // orphanRemoval = true: khi xóa một OrderItem khỏi danh sách items, JPA sẽ xóa
    // bản ghi đó khỏi DB.

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>(); // Danh sách các OrderItem có khoá ngoại trỏ về Order này

    // Hàm tiện ích để đồng bộ cả hai chiều của quan hệ 1 - N:
    // gán ngược Order vào OrderItem trước khi thêm vào danh sách của Order.
    public void addItem(OrderItem item) {
        item.setOrder(this);
        this.items.add(item);
    }

    // getters & setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}