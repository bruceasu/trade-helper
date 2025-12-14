package me.asu.analysis.risk;

import me.asu.analysis.model.Candle;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MarketRegimeTrainer {

    public static MarketRegimeModel train(List<Candle> candles) {

        Map<MarketRegime, double[]> sum = new EnumMap<>(MarketRegime.class);
        Map<MarketRegime, Integer> cnt = new EnumMap<>(MarketRegime.class);

        for (int i = 20; i < candles.size(); i++) {

            MarketRegime regime = MarketRegimeLabeler.label(candles, i);
            if (regime == MarketRegime.UNKNOWN) continue;

            RegimeFeatureExtractor.Feature f = RegimeFeatureExtractor.extract(candles, i);
            double[] v = RegimeFeatureExtractor.toVector(f);

            sum.compute(regime, (k, old) -> {
                if (old == null) {
                    return v.clone();
                } else {
                    for (int j = 0; j < old.length; j++) {
                        old[j] += v[j];
                    }
                    return old;
                }
            });

            cnt.merge(regime, 1, Integer::sum);
        }

        MarketRegimeModel model = new MarketRegimeModel();

        for (Map.Entry<MarketRegime, double[]> e : sum.entrySet()) {
            MarketRegime regime = e.getKey();
            int n = cnt.getOrDefault(regime, 0);
            if (n == 0) continue;

            double[] avg = e.getValue();
            for (int i = 0; i < avg.length; i++) {
                avg[i] /= n;
            }
            model.setCentroid(regime, avg);
        }

        return model;
    }
}
