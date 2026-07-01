package com.logistics.entity;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "vehicle")
public class Vehicle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plate_no", nullable = false, unique = true, length = 20)
    private String plateNo;

    @Column(nullable = false, length = 30)
    private String type;

    @Column(name = "load_capacity", precision = 10, scale = 2)
    private BigDecimal loadCapacity;

    @Column(precision = 10, scale = 2)
    private BigDecimal volume;

    @Column(name = "driver_id")
    private Long driverId;

    @Column(nullable = false, length = 20)
    private String status = "IDLE";

    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
    }
}
