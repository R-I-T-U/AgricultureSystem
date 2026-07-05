package org.agro.agriculturesystem.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class SoilData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 40)
    private String gridKey;

    @Column(columnDefinition = "TEXT")
    private String dataJson;

    @Column(nullable = false)
    private long expiresAt; // epoch millis

    public SoilData() {
    }

    public SoilData(String gridKey, String dataJson, long expiresAt) {
        this.gridKey = gridKey;
        this.dataJson = dataJson;
        this.expiresAt = expiresAt;
    }

    public Long getId() {
        return id;
    }

    public String getGridKey() {
        return gridKey;
    }

    public void setGridKey(String gridKey) {
        this.gridKey = gridKey;
    }

    public String getDataJson() {
        return dataJson;
    }

    public void setDataJson(String dataJson) {
        this.dataJson = dataJson;
    }

    public long getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(long expiresAt) {
        this.expiresAt = expiresAt;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() > expiresAt;
    }
}