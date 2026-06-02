package org.agro.agriculturesystem.random_forest;

import java.util.*;

public class RandomForest {

    private List<DecisionTree> trees = new ArrayList<>();

    private int numTrees;
    private int maxDepth;
    private int minSamplesSplit;

    public RandomForest(int numTrees,
                        int maxDepth,
                        int minSamplesSplit) {

        this.numTrees = numTrees;
        this.maxDepth = maxDepth;
        this.minSamplesSplit = minSamplesSplit;
    }

    public void train(List<CropData> data) {

        Random random = new Random();

        for(int i=0;i<numTrees;i++) {

            List<CropData> bootstrap =
                    new ArrayList<>();

            for(int j=0;j<data.size();j++) {

                bootstrap.add(
                        data.get(
                                random.nextInt(data.size())
                        )
                );
            }

            DecisionTree tree =
                    new DecisionTree(
                            maxDepth,
                            minSamplesSplit
                    );

            tree.train(bootstrap);

            trees.add(tree);
        }
    }

    public String predict(double[] features) {

        Map<String,Integer> votes =
                new HashMap<>();

        for(DecisionTree tree : trees) {

            String prediction =
                    tree.predict(features);

            votes.put(
                    prediction,
                    votes.getOrDefault(
                            prediction,
                            0
                    ) + 1
            );
        }

        return Collections.max(
                votes.entrySet(),
                Map.Entry.comparingByValue()
        ).getKey();
    }
}