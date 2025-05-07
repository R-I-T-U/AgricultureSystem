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
//    public ResponseEntity<PredictionResponse> predictPrice(@RequestBody PredictionRequest request) {
//        double predictedPrice = predictionService.predictCropPrice(request);
//
//        PredictionResponse response = new PredictionResponse();
//        response.setPredictedPrice(predictedPrice);
//
//        return ResponseEntity.ok(response);
//    }
//}