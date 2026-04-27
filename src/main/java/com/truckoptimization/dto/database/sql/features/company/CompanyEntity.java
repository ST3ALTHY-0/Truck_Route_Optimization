package com.truckoptimization.dto.database.sql.features.company;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.truckoptimization.dto.database.sql.features.customer.CustomerEntity;
import com.truckoptimization.dto.database.sql.features.driver.DriverEntity;
import com.truckoptimization.dto.database.sql.features.vehicle.VehicleEntity;
import com.truckoptimization.dto.database.sql.features.warehouse.WarehouseEntity;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.EqualsAndHashCode;
import lombok.Data;
import lombok.ToString;

@Data
@Entity
@Table(name = "companies")
public class CompanyEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String companyName;

    private String industry;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "company")
    private List<DriverEntity> drivers = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "company")
    private List<CustomerEntity> customers = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "company")
    private List<WarehouseEntity> warehouses = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "company")
    private List<VehicleEntity> vehicles = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}
