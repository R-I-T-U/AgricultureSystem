package org.agro.agriculturesystem.decision;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/predict")
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PredictionService predictionService;

    @Autowired
    public PredictionController(PredictionService predictionService) {
        this.predictionService = predictionService;
    }

    @PostMapping
    public ResponseEntity<PredictionResponse> predictPrice(@RequestBody PredictionRequest request) {
        try {
            // Validate request
            if (request.getCommodity() == null || request.getCommodity().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        new PredictionResponse(0, "Commodity is required")
                );
            }

            if (request.getYear() <= 0) {
                return ResponseEntity.badRequest().body(
                        new PredictionResponse(0, "Valid year is required")
                );
            }

            if (request.getMonth() == null || request.getMonth().trim().isEmpty()) {
                return ResponseEntity.badRequest().body(
                        new PredictionResponse(0, "Month is required")
                );
            }

            // Make prediction
            double predictedPrice = predictionService.predict(request);

            return ResponseEntity.ok(
                    new PredictionResponse(predictedPrice, "Success")
            );

        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(
                    new PredictionResponse(0, "Prediction failed: " + e.getMessage())
            );
        }
    }

    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        return ResponseEntity.ok("Prediction service is running");
    }
}