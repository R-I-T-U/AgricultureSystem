package org.agro.agriculturesystem.random_forest;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

    @PostMapping("/predict")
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

        int prediction = randomForestService.predict(features);

        return new CropResponse(cropMapper.getCropName(prediction));
    }
}