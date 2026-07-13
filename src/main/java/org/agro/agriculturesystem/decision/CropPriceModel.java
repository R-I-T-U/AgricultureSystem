package org.agro.agriculturesystem.decision;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

/**
 * Same architecture as before (per-commodity linear trend + decision tree
 * on residuals, weather-free) but now trains THREE independent trend+tree
 * pairs -- one each for Minimum, Maximum, and Average price -- so a
 * prediction comes back as a range instead of a single number.
 *
 * Why three separate models rather than deriving Min/Max from Average with
 * a fixed spread: the actual gap between a commodity's daily min and max
 * varies a lot (a stable staple like Potato has a tight range; something
 * like Ginger swings much more) -- fitting each target from real data
 * captures that instead of assuming a constant +/-X% band.
 *
 * Trains directly on prices_monthly_v2.csv
 * (Commodity,Year,Month,MinPrice,MaxPrice,AvgPrice,NumDailyRecords).
 *
 * Run standalone:
 *   java org.agro.agriculturesystem.decision.CropPriceModel prices_monthly_v2.csv
 */
public class CropPriceModel {

    private static final List<String> NUMERIC_FEATURES = Arrays.asList("MonthSin", "MonthCos");
    private static final List<String> CATEGORICAL_FEATURES = Collections.singletonList("Commodity");

    private final TrendCalculator minTrend = new TrendCalculator();
    private final TrendCalculator maxTrend = new TrendCalculator();
    private final TrendCalculator avgTrend = new TrendCalculator();

    private final RegressionTree minTree = new RegressionTree(6, 10, 4, 0.01);
    private final RegressionTree maxTree = new RegressionTree(6, 10, 4, 0.01);
    private final RegressionTree avgTree = new RegressionTree(6, 10, 4, 0.01);

    public static class PriceRange {
        public final double min;
        public final double avg;
        public final double max;
        public final double confidenceScore;   // 0-100
        public final String confidenceLabel;    // High / Medium / Low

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
        String csvPath = args.length > 0 ? args[0] : "prices_monthly_v2.csv";
        List<Map<String, Object>> allData = loadCsv(csvPath);
        System.out.println("Loaded " + allData.size() + " rows from " + csvPath);

        int splitYear = args.length > 1 ? Integer.parseInt(args[1]) : 2022;

        List<Map<String, Object>> trainRows = new ArrayList<>();
        List<Map<String, Object>> testRows = new ArrayList<>();
        for (Map<String, Object> row : allData) {
            int year = ((Number) row.get("Year")).intValue();
            (year < splitYear ? trainRows : testRows).add(row);
        }
        System.out.println("Train rows: " + trainRows.size() + " (< " + splitYear + ")");
        System.out.println("Test rows:  " + testRows.size() + " (>= " + splitYear + ")");

        CropPriceModel model = new CropPriceModel();
        model.train(trainRows);
        model.evaluate(testRows);

        if (!trainRows.isEmpty()) {
            String sampleCommodity = String.valueOf(trainRows.get(0).get("Commodity"));
            PriceRange prediction = model.predictPriceRange(sampleCommodity, 2027, 6);
            System.out.printf("%nExample: predicted price range for %s in 2027-06 -> %s%n", sampleCommodity, prediction);
        }
    }

    public void train(List<Map<String, Object>> trainRows) {
        trainOneTarget(trainRows, "MinPrice", minTrend, minTree);
        trainOneTarget(trainRows, "MaxPrice", maxTrend, maxTree);
        trainOneTarget(trainRows, "AvgPrice", avgTrend, avgTree);
    }

    /** Full set of commodities the model was trained on -- useful for populating a frontend dropdown dynamically. */
    public Set<String> getKnownCommodities() {
        return avgTrend.getKnownCommodities();
    }

    private void trainOneTarget(List<Map<String, Object>> trainRows, String priceColumn,
                                TrendCalculator trend, RegressionTree tree) {
        // TrendCalculator.fit expects a column literally named "Average" as
        // the target it reads -- so build a per-target copy of the rows
        // with that target's price under the "Average" key.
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

    /** Predict a price RANGE for any Commodity/Year/Month -- past, present, or future. No weather needed. */
    public PriceRange predictPriceRange(String commodity, int year, int month) {
        if (!avgTrend.hasCommodity(commodity)) {
            throw new IllegalArgumentException("Unknown commodity (not present in training data): " + commodity);
        }
        double min = predictOne(commodity, year, month, minTrend, minTree);
        double avg = predictOne(commodity, year, month, avgTrend, avgTree);
        double max = predictOne(commodity, year, month, maxTrend, maxTree);

        // Guard against the three independent models ever crossing over
        // (e.g. predicted min slightly above predicted avg) -- sort them
        // so the output is always a sane, ordered range.
        double lo = Math.min(min, Math.min(avg, max));
        double hi = Math.max(min, Math.max(avg, max));
        double mid = min + avg + max - lo - hi;

        double confidenceScore = computeConfidence(commodity, year, month);
        String confidenceLabel = confidenceScore >= 75 ? "High" : confidenceScore >= 45 ? "Medium" : "Low";

        return new PriceRange(lo, mid, hi, confidenceScore, confidenceLabel);
    }

    /**
     * Confidence is a heuristic, not a statistical guarantee -- it combines
     * three things that genuinely affect how much to trust a prediction:
     *
     *   1. Extrapolation distance: how many years past the last training
     *      data point is this prediction? The trend line's accuracy
     *      degrades the further out it's asked to extrapolate.
     *   2. Leaf sample size: how many historical monthly records actually
     *      informed the tree leaf this prediction landed in? A leaf built
     *      from 4 data points is much less trustworthy than one built
     *      from 40.
     *   3. Leaf residual volatility: how much did actual prices vary
     *      within that leaf, relative to the commodity's typical
     *      historical price level? A commodity whose price swings wildly
     *      even within one seasonal bucket is inherently harder to pin
     *      down than a stable one. This is deliberately measured against
     *      the STABLE historical average price, not the future
     *      extrapolated prediction -- otherwise a prediction further in
     *      the future (larger trend-inflated price) would look "less
     *      volatile" purely because the denominator grew, which would
     *      make confidence rise with distance into the future. It must
     *      never do that.
     *
     * Score starts at 100 and is penalized by each factor, floored at 5
     * (never claim absolute zero confidence) and capped at 99 (never claim
     * total certainty).
     */
    private double computeConfidence(String commodity, int year, int month) {
        double fractionalYear = year + (month - 1) / 12.0;
        double maxObservedYear = avgTrend.getMaxObservedYear(commodity);
        double yearsBeyondTraining = Math.max(0, fractionalYear - maxObservedYear);
        double extrapolationPenalty = Math.min(50, yearsBeyondTraining * 10); // -10 points per year beyond training data, capped at -50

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

    public void evaluate(List<Map<String, Object>> testRows) {
        if (testRows.isEmpty()) {
            System.out.println("No test rows to evaluate on.");
            return;
        }

        double[] sumAbsPctError = new double[3]; // min, avg, max
        int evaluated = 0;
        int skippedUnknownCommodity = 0;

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

            if (actualMin != 0) sumAbsPctError[0] += Math.abs((predicted.min - actualMin) / actualMin);
            if (actualAvg != 0) sumAbsPctError[1] += Math.abs((predicted.avg - actualAvg) / actualAvg);
            if (actualMax != 0) sumAbsPctError[2] += Math.abs((predicted.max - actualMax) / actualMax);
            evaluated++;
        }

        if (evaluated == 0) {
            System.out.println("Nothing evaluable (all test commodities were unseen in training).");
            return;
        }

        System.out.printf("%nEvaluation on held-out future data (n=%d, skipped %d unseen-commodity rows):%n",
                evaluated, skippedUnknownCommodity);
        System.out.printf("  MAPE (Min)  = %.1f%%%n", 100.0 * sumAbsPctError[0] / evaluated);
        System.out.printf("  MAPE (Avg)  = %.1f%%%n", 100.0 * sumAbsPctError[1] / evaluated);
        System.out.printf("  MAPE (Max)  = %.1f%%%n", 100.0 * sumAbsPctError[2] / evaluated);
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