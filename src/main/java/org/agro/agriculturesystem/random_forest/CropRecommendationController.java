package org.agro.agriculturesystem.random_forest;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Mapped to /api/predict to match the fetch("/api/predict") call already
// in crop-recommend.js — no frontend changes needed.
@RestController
@RequestMapping("/api")
public class CropRecommendationController {

    private final RandomForestService randomForestService;
    private final CropMapper cropMapper;
    private final FeatureMapper featureMapper;

    public CropRecommendationController(
            RandomForestService randomForestService,
            CropMapper cropMapper,
            FeatureMapper featureMapper) {

        this.randomForestService = randomForestService;
        this.cropMapper = cropMapper;
        this.featureMapper = featureMapper;
    }

    @PostMapping("/recommend")
    public CropResponse predict(@RequestBody CropRequest request) {

        double[] features = {
                request.getN(),
                request.getP(),
                request.getK(),
                request.getSoilPH(),
                featureMapper.getSoilTypeCode(request.getSoilType()),
                request.getOrganicCarbon(),
                request.getTemperature(),
                request.getHumidity(),
                request.getRainfall(),
                request.getWindSpeed(),
                request.getAltitude(),
                featureMapper.getSeasonCode(request.getSeason()),
                featureMapper.getIrrigationCode(request.getIrrigationType()),
                featureMapper.getPreviousCropCode(request.getPreviousCrop())
        };

        System.out.println("[PREDICT] Request: N=" + request.getN() + " P=" + request.getP() + " K=" + request.getK()
                + " pH=" + request.getSoilPH() + " Soil_Type=" + request.getSoilType()
                + " Organic_Carbon=" + request.getOrganicCarbon() + " Temp=" + request.getTemperature()
                + " Humidity=" + request.getHumidity() + " Rainfall=" + request.getRainfall()
                + " Wind_Speed=" + request.getWindSpeed() + " Altitude=" + request.getAltitude()
                + " Season=" + request.getSeason() + " Irrigation=" + request.getIrrigationType()
                + " Previous_Crop=" + request.getPreviousCrop());

        RandomForest.PredictionResult result = randomForestService.predictWithDetails(features);

        // Top 3 candidates by vote share (including the winner), so the
        // frontend can show "Wheat (62%), Barley (21%), Maize (9%)" etc.
        List<CropResponse.CropVote> alternatives = result.getVotes().entrySet().stream()
                .sorted(Map.Entry.<Integer, Integer>comparingByValue().reversed())
                .limit(3)
                .map(entry -> new CropResponse.CropVote(
                        cropMapper.getCropName(entry.getKey()),
                        (entry.getValue() / (double) result.getTotalVotes()) * 100.0))
                .collect(Collectors.toList());

        CropResponse response = new CropResponse(
                cropMapper.getCropName(result.getPredictedClass()),
                result.getConfidence(),
                randomForestService.getTestAccuracy(),
                alternatives
        );

        System.out.println("[PREDICT] Result: recommendedCrop=" + response.getRecommendedCrop()
                + " confidence=" + String.format("%.1f", response.getConfidence()) + "%"
                + " modelAccuracy=" + String.format("%.1f", response.getModelAccuracy()) + "%"
                + " alternatives=" + alternatives.stream()
                .map(a -> a.getCrop() + ":" + String.format("%.1f", a.getVotePercentage()) + "%")
                .collect(Collectors.joining(", ")));

        return response;
    }
}