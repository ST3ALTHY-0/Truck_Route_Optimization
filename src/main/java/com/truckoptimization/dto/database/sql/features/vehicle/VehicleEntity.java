package com.truckoptimization.dto.database.sql.features.vehicle;

import java.time.LocalDateTime;

import com.truckoptimization.dto.database.sql.features.company.CompanyEntity;
import com.truckoptimization.dto.database.sql.features.warehouse.WarehouseEntity;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vehicles")
public class VehicleEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "warehouse_id")
    private WarehouseEntity warehouse;

    @Column(nullable = false, unique = true)
    private String plateNumber;

    private String vehicleType;

    private Integer capacity;

    private String status;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
