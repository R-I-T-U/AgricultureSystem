//package org.agro.agriculturesystem.decision;
//
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/api")
//@CrossOrigin(origins = "*") // For development purposes
//public class PredictionController {
//
//    private final PredictionService predictionService;
//
//    @Autowired
//    public PredictionController(PredictionService predictionService) {
//        this.predictionService = predictionService;
//    }
//
//    @PostMapping("/predict")
//    public ResponseEntity<?> predictPrice(@RequestBody PredictionRequest request) {
//        try {
//            // Validate request
//            if (request.getCrop() == null || request.getCrop().isEmpty()) {
//                return ResponseEntity.badRequest().body("Crop type is required");
//            }
//
//            // Log input for debugging
//            System.out.println("Prediction request received: " + request);
//
//            double predictedPrice = predictionService.predictCropPrice(request);
//
//            // Check for NaN
//            if (Double.isNaN(predictedPrice)) {
//                System.err.println("Prediction returned NaN for input: " + request);
//                return ResponseEntity.internalServerError().body("Unable to generate prediction");
//            }
//
//            // Log successful prediction
//            System.out.println("Predicted price: " + predictedPrice);
//
//            PredictionResponse response = new PredictionResponse();
//            response.setPredictedPrice(predictedPrice);
//
//            return ResponseEntity.ok(response);
//        } catch (Exception e) {
//            System.err.println("Prediction error: " + e.getMessage());
//            return ResponseEntity.internalServerError().body("Prediction failed: " + e.getMessage());
//        }
//    }
//}