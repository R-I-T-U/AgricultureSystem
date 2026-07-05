//package org.agro.agriculturesystem.random_forest;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.stereotype.Service;
//
//@Service
//public class RandomForestService {
//
//    private RandomForest forest;
//
//    @PostConstruct
//    public void trainModel() {
//
//        try {
//
//            List<DataRecord> trainingData =
//                    CSVLoader.load("crop_train.csv");
//
//            forest = new RandomForest(
//                    100,
//                    10,
//                    5,
//                    4
//            );
//
//            forest.train(trainingData);
//
//        } catch(Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    public int predict(double[] features) {
//        return forest.predict(features);
//    }
//}