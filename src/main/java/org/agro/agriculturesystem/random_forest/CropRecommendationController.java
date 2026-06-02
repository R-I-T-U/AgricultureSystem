package org.agro.agriculturesystem.random_forest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/crop")
public class CropRecommendationController {

    @Autowired
    private CropRecommendationService service;

    @PostMapping("/predict")
    public String predict(
            @RequestBody PredictionRequest request) {

        double[] features = {
                request.getN(),
                request.getP(),
                request.getK(),
                request.getSoilPH(),

                encodeSoilType(...),

        request.getOrganicCarbon(),
                request.getTemperature(),
                request.getHumidity(),
                request.getRainfall(),
                request.getWindSpeed(),
                request.getAltitude(),

                encodeSeason(...),
        encodeIrrigation(...),
        encodePreviousCrop(...)
        };

        return service.predict(features);
    }
}