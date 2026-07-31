package org.agro.agriculturesystem.decision;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.io.Serializable;
import java.util.*;

public class CropPriceModel implements Serializable {
    private static final long serialVersionUID = 1L;

    private static final List<String> NUMERIC_FEATURES = Arrays.asList("MonthSin", "MonthCos");
    private static final List<String> CATEGORICAL_FEATURES = Collections.singletonList("Commodity");
    private static final int TEST_MONTHS_PER_COMMODITY = 2; // last N months of each commodity's history held out for test

    private final TrendCalculator minTrend = new TrendCalculator();
    private final TrendCalculator maxTrend = new TrendCalculator();
    private final TrendCalculator avgTrend = new TrendCalculator();

    private final RegressionTree minTree = new RegressionTree(6, 10, 4, 0.01);
    private final RegressionTree maxTree = new RegressionTree(6, 10, 4, 0.01);
    private final RegressionTree avgTree = new RegressionTree(6, 10, 4, 0.01);

    public static class PriceRange implements Serializable {
        private static final long serialVersionUID = 1L;

        public final double min;
        public final double avg;
        public final double max;
        public final double confidenceScore;
        public final String confidenceLabel;

        public PriceRange(double min, double avg, double max, double confidenceScore, String confidenceLabel) {
            this.min = min;
            this.avg = avg;
            this.max = max;
            this.confidenceScore = confidenceScore;
            this.confidenceLabel = confidenceLabel;
        }

        @Override
        public String toString() {
            return String.format("Min=%.2f, Avg=%.2f, Max=%.2f, Confidence=%s (%.0f%%)",
                    min, avg, max, confidenceLabel, confidenceScore);
        }
    }

    public static void main(String[] args) throws IOException {
        List<Map<String, Object>> allData = loadCsv("MonthlyAveragePrice_10.csv"); // your combined file
        System.out.println("Loaded " + allData.size() + " total rows");

        List<Map<String, Object>> trainRows = new ArrayList<>();
        List<Map<String, Object>> testRows = new ArrayList<>();
        splitTrainTest(allData, trainRows, testRows);

        System.out.println("Train rows: " + trainRows.size());
        System.out.println("Test rows:  " + testRows.size());

        CropPriceModel model = new CropPriceModel();
        model.train(trainRows);
        model.evaluate(testRows, "model_cache/dt_predictions.csv");
    }

    /**
     * Per-commodity chronological split: the LAST TEST_MONTHS_PER_COMMODITY
     * rows (by Year, Month) of each commodity's history go to test, the
     * rest go to train. This mirrors a real deployment scenario -- the
     * model must predict future prices it has never seen, not interpolate
     * randomly-shuffled months from the middle of its own training range.
     */
    private static void splitTrainTest(List<Map<String, Object>> allData,
                                       List<Map<String, Object>> trainRows,
                                       List<Map<String, Object>> testRows) {
        Map<String, List<Map<String, Object>>> byCommodity = new TreeMap<>();
        for (Map<String, Object> row : allData) {
            String commodity = String.valueOf(row.get("Commodity"));
            byCommodity.computeIfAbsent(commodity, k -> new ArrayList<>()).add(row);
        }

        for (Map.Entry<String, List<Map<String, Object>>> entry : byCommodity.entrySet()) {
            List<Map<String, Object>> rows = entry.getValue();

            rows.sort((a, b) -> {
                double ay = ((Number) a.get("Year")).doubleValue() + (((Number) a.get("Month")).doubleValue() - 1) / 12.0;
                double by = ((Number) b.get("Year")).doubleValue() + (((Number) b.get("Month")).doubleValue() - 1) / 12.0;
                return Double.compare(ay, by);
            });

            int testCount = Math.min(TEST_MONTHS_PER_COMMODITY, Math.max(0, rows.size() - 12)); // keep at least 12 points for training (MIN_POINTS_FOR_TREND)
            int splitIndex = rows.size() - testCount;

            trainRows.addAll(rows.subList(0, splitIndex));
            testRows.addAll(rows.subList(splitIndex, rows.size()));
        }
    }

    public void train(List<Map<String, Object>> trainRows) {
        trainOneTarget(trainRows, "MinPrice", minTrend, minTree);
        trainOneTarget(trainRows, "MaxPrice", maxTrend, maxTree);
        trainOneTarget(trainRows, "AvgPrice", avgTrend, avgTree);
    }

    public Set<String> getKnownCommodities() {
        return avgTrend.getKnownCommodities();
    }

    private void trainOneTarget(List<Map<String, Object>> trainRows, String priceColumn,
                                TrendCalculator trend, RegressionTree tree) {
        List<Map<String, Object>> forTrend = new ArrayList<>();
        for (Map<String, Object> row : trainRows) {
            Map<String, Object> copy = new HashMap<>(row);
            copy.put("Average", row.get(priceColumn));
            forTrend.add(copy);
        }
        trend.fit(forTrend, "Average");

        List<Map<String, Object>> enriched = new ArrayList<>();
        for (Map<String, Object> row : trainRows) {
            Map<String, Object> copy = new HashMap<>(row);
            String commodity = String.valueOf(row.get("Commodity"));
            double year = ((Number) row.get("Year")).doubleValue();
            double month = ((Number) row.get("Month")).doubleValue();
            double actual = ((Number) row.get(priceColumn)).doubleValue();

            double fractionalYear = year + (month - 1) / 12.0;
            double trendValue = trend.predict(commodity, fractionalYear);
            copy.put("Residual", actual - trendValue);
            addCyclicalMonth(copy, month);
            enriched.add(copy);
        }

        tree.fit(enriched, "Residual", NUMERIC_FEATURES, CATEGORICAL_FEATURES);
    }

    private void addCyclicalMonth(Map<String, Object> row, double month) {
        row.put("MonthSin", Math.sin(2 * Math.PI * month / 12.0));
        row.put("MonthCos", Math.cos(2 * Math.PI * month / 12.0));
    }

    private double predictOne(String commodity, int year, int month, TrendCalculator trend, RegressionTree tree) {
        double fractionalYear = year + (month - 1) / 12.0;
        double trendValue = trend.predict(commodity, fractionalYear);

        Map<String, Object> features = new HashMap<>();
        features.put("Commodity", commodity);
        addCyclicalMonth(features, month);

        double residual = tree.predict(features);
        return trendValue + residual;
    }

    public PriceRange predictPriceRange(String commodity, int year, int month) {
        if (!avgTrend.hasCommodity(commodity)) {
            throw new IllegalArgumentException("Unknown commodity (not present in training data): " + commodity);
        }
        double min = predictOne(commodity, year, month, minTrend, minTree);
        double avg = predictOne(commodity, year, month, avgTrend, avgTree);
        double max = predictOne(commodity, year, month, maxTrend, maxTree);

        double lo = Math.min(min, Math.min(avg, max));
        double hi = Math.max(min, Math.max(avg, max));
        double mid = min + avg + max - lo - hi;

        double confidenceScore = computeConfidence(commodity, year, month);
        String confidenceLabel = confidenceScore >= 75 ? "High" : confidenceScore >= 45 ? "Medium" : "Low";

        return new PriceRange(lo, mid, hi, confidenceScore, confidenceLabel);
    }

    private double computeConfidence(String commodity, int year, int month) {
        double fractionalYear = year + (month - 1) / 12.0;
        double maxObservedYear = avgTrend.getMaxObservedYear(commodity);
        double yearsBeyondTraining = Math.max(0, fractionalYear - maxObservedYear);
        double extrapolationPenalty = Math.min(50, yearsBeyondTraining * 10);

        Map<String, Object> features = new HashMap<>();
        features.put("Commodity", commodity);
        addCyclicalMonth(features, month);
        Node leaf = avgTree.predictLeaf(features);

        int sampleCount = leaf.getSampleCount();
        double samplePenalty;
        if (sampleCount >= 30) samplePenalty = 0;
        else if (sampleCount >= 10) samplePenalty = 5;
        else samplePenalty = 15;

        double historicalAvgPrice = avgTrend.getAveragePrice(commodity);
        double relativeVolatility = historicalAvgPrice > 0 ? leaf.getResidualStdDev() / historicalAvgPrice : 0;
        double volatilityPenalty;
        if (relativeVolatility > 0.30) volatilityPenalty = 20;
        else if (relativeVolatility > 0.15) volatilityPenalty = 10;
        else volatilityPenalty = 0;

        double score = 100 - extrapolationPenalty - samplePenalty - volatilityPenalty;
        return Math.max(5, Math.min(99, score));
    }

    public void evaluate(List<Map<String, Object>> testRows, String outputCsvPath) {
        if (testRows.isEmpty()) {
            System.out.println("No test rows to evaluate on.");
            return;
        }

        double[] sumAbsPctError = new double[3];
        int evaluated = 0;
        int skippedUnknownCommodity = 0;

        java.io.File outFile = new java.io.File(outputCsvPath);
        java.io.File parent = outFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        try (java.io.PrintWriter writer = new java.io.PrintWriter(new java.io.FileWriter(outFile))) {
            writer.println("commodity,year,month,actual_min,actual_avg,actual_max,pred_min,pred_avg,pred_max");

            for (Map<String, Object> row : testRows) {
                String commodity = String.valueOf(row.get("Commodity"));
                if (!avgTrend.hasCommodity(commodity)) {
                    skippedUnknownCommodity++;
                    continue;
                }
                int year = ((Number) row.get("Year")).intValue();
                int month = ((Number) row.get("Month")).intValue();
                double actualMin = ((Number) row.get("MinPrice")).doubleValue();
                double actualMax = ((Number) row.get("MaxPrice")).doubleValue();
                double actualAvg = ((Number) row.get("AvgPrice")).doubleValue();

                PriceRange predicted = predictPriceRange(commodity, year, month);

                writer.println(commodity + "," + year + "," + month + "," +
                        actualMin + "," + actualAvg + "," + actualMax + "," +
                        predicted.min + "," + predicted.avg + "," + predicted.max);

                if (actualMin != 0) sumAbsPctError[0] += Math.abs((predicted.min - actualMin) / actualMin);
                if (actualAvg != 0) sumAbsPctError[1] += Math.abs((predicted.avg - actualAvg) / actualAvg);
                if (actualMax != 0) sumAbsPctError[2] += Math.abs((predicted.max - actualMax) / actualMax);
                evaluated++;
            }
        } catch (java.io.IOException e) {
            System.err.println("Failed to write " + outputCsvPath + ": " + e.getMessage());
        }

        if (evaluated == 0) {
            System.out.println("Nothing evaluable (all test commodities were unseen in training).");
            return;
        }

        System.out.printf("%nEvaluation (n=%d, skipped %d unseen-commodity rows):%n",
                evaluated, skippedUnknownCommodity);
        System.out.printf("  MAPE (Min)  = %.1f%%%n", 100.0 * sumAbsPctError[0] / evaluated);
        System.out.printf("  MAPE (Avg)  = %.1f%%%n", 100.0 * sumAbsPctError[1] / evaluated);
        System.out.printf("  MAPE (Max)  = %.1f%%%n", 100.0 * sumAbsPctError[2] / evaluated);
        System.out.println("Predictions written to " + outputCsvPath);
    }

    private static List<Map<String, Object>> loadCsv(String path) throws IOException {
        List<Map<String, Object>> rows = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(path))) {
            String header = reader.readLine();
            if (header == null) throw new IOException("Empty CSV: " + path);
            String[] columns = header.split(",");

            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] values = line.split(",");
                if (values.length != columns.length) continue;

                Map<String, Object> row = new HashMap<>();
                for (int i = 0; i < columns.length; i++) {
                    String col = columns[i].trim();
                    String val = values[i].trim();
                    if (col.equals("Commodity")) {
                        row.put(col, val);
                    } else {
                        try {
                            row.put(col, Double.parseDouble(val));
                        } catch (NumberFormatException e) {
                            row.put(col, val);
                        }
                    }
                }
                rows.add(row);
            }
        }
        return rows;
    }
}