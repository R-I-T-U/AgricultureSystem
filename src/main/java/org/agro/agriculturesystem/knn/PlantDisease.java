package org.agro.agriculturesystem.knn;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlantDisease {
    private String name;
    private String description;
    private String treatment;
    private List<String> preventionTips;
    private double[] features; // Color and texture features for KNN comparison
}