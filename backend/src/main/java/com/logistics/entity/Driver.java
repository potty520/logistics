package com.logistics.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "driver")
public class Driver {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(length = 20)
    private String phone;

    @Column(name = "id_card", length = 30)
    private String idCard;

    @Column(name = "license_no", length = 50)
    private String licenseNo;

    @Column(name = "license_type", length = 10)
    private String licenseType;

    @Column(nullable = false, length = 20)
    private String status = "AVAILABLE";

    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
    }
}
