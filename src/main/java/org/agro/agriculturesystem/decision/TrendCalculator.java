package org.agro.agriculturesystem.decision;

import java.io.Serializable;
import java.util.*;

/**
 * Fits a simple linear trend line (price ~ time) PER COMMODITY, using
 * ordinary least squares computed directly from the normal equations --
 * a handful of sums, nothing fancy, not a second "model" in any real
 * sense.
 *
 * Why this exists: a decision tree cannot extrapolate past the range of
 * Year values it was trained on -- any future year just falls into
 * whichever leaf covers the highest years seen in training, so it
 * silently repeats old prices. This class captures the one thing a tree
 * structurally can't: "prices drift upward (or downward) over time."
 * The tree is then trained on the RESIDUAL (actual - trend), so it only
 * has to learn seasonality and weather effects, which is what trees are
 * actually good at.
 *
 * Final prediction = trend(commodity, futureTime) + tree.predict(seasonalFeatures)
 */
public class TrendCalculator implements Serializable {
    private static final long serialVersionUID = 1L;
    // ... rest unchanged

    /** slope = price change per year, intercept = price at fractionalYear == 0 */
    public static class Trend implements Serializable {
        private static final long serialVersionUID = 1L;
        public final double slope;
        public final double intercept;

        public Trend(double slope, double intercept) {
            this.slope = slope;
            this.intercept = intercept;
        }

        public double predict(double fractionalYear) {
            return intercept + slope * fractionalYear;
        }
    }

    private final Map<String, Trend> trendsByCommodity = new HashMap<>();
    private final Map<String, Double> maxObservedYearByCommodity = new HashMap<>();
    private final Map<String, Double> averagePriceByCommodity = new HashMap<>();
    private static final int MIN_POINTS_FOR_TREND = 12; // need at least ~1 year of monthly data to trust a slope

    /**
     * @param data rows must contain "Commodity" (String), "Year" (Number), "Month" (Number), targetKey (Number)
     */
    public void fit(List<Map<String, Object>> data, String targetKey) {
        Map<String, List<double[]>> byCommodity = new HashMap<>();

        for (Map<String, Object> row : data) {
            String commodity = String.valueOf(row.get("Commodity"));
            double year = ((Number) row.get("Year")).doubleValue();
            double month = ((Number) row.get("Month")).doubleValue();
            double price = ((Number) row.get(targetKey)).doubleValue();

            double fractionalYear = year + (month - 1) / 12.0;
            byCommodity.computeIfAbsent(commodity, k -> new ArrayList<>())
                    .add(new double[]{fractionalYear, price});

            maxObservedYearByCommodity.merge(commodity, fractionalYear, Math::max);
        }

        for (Map.Entry<String, List<double[]>> entry : byCommodity.entrySet()) {
            trendsByCommodity.put(entry.getKey(), fitOne(entry.getValue()));
            double avgPrice = entry.getValue().stream().mapToDouble(p -> p[1]).average().orElse(0);
            averagePriceByCommodity.put(entry.getKey(), avgPrice);
        }
    }

    private Trend fitOne(List<double[]> points) {
        if (points.size() < MIN_POINTS_FOR_TREND) {
            // Not enough history to trust a slope -- fall back to a flat
            // line at the mean price rather than risk a wild extrapolation
            // fit to a handful of points.
            double meanPrice = points.stream().mapToDouble(p -> p[1]).average().orElse(0);
            return new Trend(0.0, meanPrice);
        }

        int n = points.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        for (double[] p : points) {
            sumX += p[0];
            sumY += p[1];
            sumXY += p[0] * p[1];
            sumXX += p[0] * p[0];
        }

        double denominator = n * sumXX - sumX * sumX;
        if (Math.abs(denominator) < 1e-9) {
            // all x values identical (shouldn't happen with real monthly data, but guard anyway)
            return new Trend(0.0, sumY / n);
        }

        double slope = (n * sumXY - sumX * sumY) / denominator;
        double intercept = (sumY - slope * sumX) / n;
        return new Trend(slope, intercept);
    }

    public double predict(String commodity, double fractionalYear) {
        Trend trend = trendsByCommodity.get(commodity);
        if (trend == null) {
            throw new IllegalArgumentException("No trend fitted for commodity: " + commodity
                    + " -- it wasn't present in the training data");
        }
        return trend.predict(fractionalYear);
    }

    public boolean hasCommodity(String commodity) {
        return trendsByCommodity.containsKey(commodity);
    }

    public Trend getTrend(String commodity) {
        return trendsByCommodity.get(commodity);
    }

    public Set<String> getKnownCommodities() {
        return trendsByCommodity.keySet();
    }

    /** Latest fractional year (e.g. 2023.75) actually seen in training data for this commodity. */
    public double getMaxObservedYear(String commodity) {
        return maxObservedYearByCommodity.getOrDefault(commodity, Double.NaN);
    }

    /** Mean historical price for this commodity across all training data -- a stable
     *  (year-independent) reference point, unlike a future extrapolated prediction. */
    public double getAveragePrice(String commodity) {
        return averagePriceByCommodity.getOrDefault(commodity, Double.NaN);
    }
}