package com.truckoptimization.dto.database.sql.features.warehouse;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.truckoptimization.dto.database.sql.features.company.CompanyEntity;
import com.truckoptimization.dto.database.sql.features.driver.DriverEntity;
import com.truckoptimization.dto.database.sql.features.location.LocationEntity;
import com.truckoptimization.dto.database.sql.features.vehicle.VehicleEntity;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "warehouses")
public class WarehouseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private CompanyEntity company;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "location_id", nullable = false)
    private LocationEntity location;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "warehouse")
    private List<DriverEntity> drivers = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "warehouse")
    private List<VehicleEntity> vehicles = new ArrayList<>();

    @Column(nullable = false)
    private String warehouseName;

    private String openTime;

    private String closeTime;

    @CreationTimestamp
    private LocalDateTime createdAt;
}
