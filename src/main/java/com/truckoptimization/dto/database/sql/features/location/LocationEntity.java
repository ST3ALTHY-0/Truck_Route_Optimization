package com.truckoptimization.dto.database.sql.features.location;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.truckoptimization.dto.database.sql.features.customer.CustomerEntity;
import com.truckoptimization.dto.database.sql.features.warehouse.WarehouseEntity;

import lombok.Data;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.OneToMany;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Entity
public class LocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique =  true)
    private String address;

    private Double latitude;

    private Double longitude;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "location")
    private List<CustomerEntity> customers = new ArrayList<>();

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "location")
    private List<WarehouseEntity> warehouses = new ArrayList<>();

    @CreationTimestamp
    private LocalDateTime createdAt;
}