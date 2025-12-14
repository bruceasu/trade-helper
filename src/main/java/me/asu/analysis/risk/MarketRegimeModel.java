package me.asu.analysis.risk;

import java.util.EnumMap;
import java.util.Map;

public class MarketRegimeModel {

    private final Map<MarketRegime, double[]> centroids = new EnumMap<>(MarketRegime.class);

    public void setCentroid(MarketRegime regime, double[] vec) {
        centroids.put(regime, vec);
    }

    public double[] getCentroid(MarketRegime regime) {
        return centroids.get(regime);
    }

    /**
     * 给某根 K 线分类（ML 结果）
     */
    public MarketRegime classify(RegimeFeatureExtractor.Feature f) {
        double[] v = RegimeFeatureExtractor.toVector(f);
        MarketRegime best = MarketRegime.UNKNOWN;
        double bestDist = Double.MAX_VALUE;

        for (Map.Entry<MarketRegime, double[]> e : centroids.entrySet()) {
            if (e.getKey() == MarketRegime.UNKNOWN) continue; // 忽略 UNKNOWN
            double dist = RegimeFeatureExtractor.distance(v, e.getValue());
            if (dist < bestDist) {
                bestDist = dist;
                best = e.getKey();
            }
        }
        return best;
    }
}
