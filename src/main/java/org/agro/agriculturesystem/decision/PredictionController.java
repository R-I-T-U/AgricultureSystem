package org.agro.agriculturesystem.decision;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class PredictionController {

    @Autowired
    private PredictionService predictionService;

    @PostMapping("/predict")
    public ResponseEntity<?> predictPrice(@RequestBody PredictionRequest request) {
        try {
            if (request.getCommodity() == null || request.getCommodity().isEmpty()) {
                return ResponseEntity.badRequest().body("Commodity is required");
            }

            if (request.getYear() <= 0 || request.getMonth() <= 0 || request.getMonth() > 12) {
                return ResponseEntity.badRequest().body("Valid year and month (1-12) are required");
            }

            CropPriceModel.PriceRange range = predictionService.predictCropPrice(request);

            if (Double.isNaN(range.avg)) {
                System.err.println("Prediction returned NaN for input: " + request);
                return ResponseEntity.internalServerError().body("Unable to generate prediction");
            }

            PredictionResponse response = PredictionResponse.from(range,
                    "Prediction based on historical seasonal trends for this commodity.");

            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            // Thrown by CropPriceModel when the commodity wasn't in the training data
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            System.err.println("Prediction error: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Prediction failed: " + e.getMessage());
        }
    }

    /** Lets the frontend populate the crop dropdown dynamically instead of hardcoding the list. */
    @GetMapping("/commodities")
    public ResponseEntity<Set<String>> getAvailableCommodities() {
        return ResponseEntity.ok(predictionService.getAvailableCommodities());
    }
}