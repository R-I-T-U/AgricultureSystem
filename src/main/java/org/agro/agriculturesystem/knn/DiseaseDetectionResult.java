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
public class DiseaseDetectionResult {
    private String disease;
    private int confidence;
    private String description;
    private String treatment;
    private List<String> preventionTips;
}