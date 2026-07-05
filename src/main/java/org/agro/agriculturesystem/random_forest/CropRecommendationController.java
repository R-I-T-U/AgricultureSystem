//package org.agro.agriculturesystem.random_forest;
//
//import org.springframework.web.bind.annotation.PostMapping;
//import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/crops")
//public class CropRecommendationController {
//
//    private final RandomForestService randomForestService;
//    private final CropMapper cropMapper;
//
//    public CropRecommendationController(
//            RandomForestService randomForestService,
//            CropMapper cropMapper) {
//
//        this.randomForestService = randomForestService;
//        this.cropMapper = cropMapper;
//    }
//
//    @PostMapping("/recommend")
//    public CropResponse recommend(
//            @RequestBody CropRequest request) {
//
//        double[] features = {
//
//                request.getN(),
//                request.getP(),
//                request.getK(),
//                request.getSoilPH(),
//                request.getSoilType(),
//                request.getOrganicCarbon(),
//                request.getTemperature(),
//                request.getHumidity(),
//                request.getRainfall(),
//                request.getWindSpeed(),
//                request.getAltitude(),
//                request.getSeason(),
//                request.getIrrigationType(),
//                request.getPreviousCrop()
//        };
//
//        int prediction =
//                randomForestService.predict(features);
//
//        return new CropResponse(
//                cropMapper.getCropName(prediction)
//        );
//    }
//}
