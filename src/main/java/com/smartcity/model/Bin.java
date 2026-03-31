package com.smartcity.model;

import com.smartcity.model.enums.BinStatus;
import com.smartcity.model.enums.WasteCategory;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "bins")
public class Bin {

    @Id
    private Long id;

    @Column(name = "location", nullable = false)
    private String location;

    // ✅ Only enum-based category (Removed wasteType string)
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private WasteCategory category;

    @Column(name = "latitude", nullable = false)
    private double latitude;

    @Column(name = "longitude", nullable = false)
    private double longitude;

    @Column(name = "fill_level")
    private int fillLevel;

    @Column(name = "battery_percentage")
    private int batteryPercentage;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private BinStatus status;

    @Column(name = "collection_status")
    private String collectionStatus;

    @Column(name = "collector_name")
    private String collectorName;

    @Column(name = "collection_time")
    private LocalDateTime collectionTime;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @Column(name = "capacity")
    private Integer capacity;

    @Column(name = "last_emptied_time")
    private LocalDateTime lastEmptiedTime;

    // ================= GETTERS & SETTERS =================

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public WasteCategory getCategory() { return category; }
    public void setCategory(WasteCategory category) { this.category = category; }

    public double getLatitude() { return latitude; }
    public void setLatitude(double latitude) { this.latitude = latitude; }

    public double getLongitude() { return longitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }

    public int getFillLevel() { return fillLevel; }
    public void setFillLevel(int fillLevel) { this.fillLevel = fillLevel; }

    public int getBatteryPercentage() { return batteryPercentage; }
    public void setBatteryPercentage(int batteryPercentage) { this.batteryPercentage = batteryPercentage; }

    public BinStatus getStatus() { return status; }
    public void setStatus(BinStatus status) { this.status = status; }

    public String getCollectionStatus() { return collectionStatus; }
    public void setCollectionStatus(String collectionStatus) { this.collectionStatus = collectionStatus; }

    public String getCollectorName() { return collectorName; }
    public void setCollectorName(String collectorName) { this.collectorName = collectorName; }

    public LocalDateTime getCollectionTime() { return collectionTime; }
    public void setCollectionTime(LocalDateTime collectionTime) { this.collectionTime = collectionTime; }

    public LocalDateTime getLastUpdated() { return lastUpdated; }
    public void setLastUpdated(LocalDateTime lastUpdated) { this.lastUpdated = lastUpdated; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public LocalDateTime getLastEmptiedTime() { return lastEmptiedTime; }
    public void setLastEmptiedTime(LocalDateTime lastEmptiedTime) { this.lastEmptiedTime = lastEmptiedTime; }
}