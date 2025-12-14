package me.asu.analysis.index;

import me.asu.analysis.model.Candle;

import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * 标准差（σ）
 * 用于止盈合理性、波动率补充指标
 */
public class StdCalculator {

    public static void compute(List<Candle> candles, int period) {

        Queue<Double> window = new LinkedList<>();

        for (int i = 0; i < candles.size(); i++) {
            Candle c = candles.get(i);
            window.add(c.close);

            if (window.size() > period) {
                window.poll();
            }

            if (window.size() < period) {
                c.indicators.put("std", 0.0);
                continue;
            }

            double mean = window.stream().mapToDouble(x -> x).average().orElse(0);

            double variance = window.stream()
                    .map(x -> (x - mean) * (x - mean))
                    .mapToDouble(x -> x)
                    .average()
                    .orElse(0);

            c.indicators.put("std", Math.sqrt(variance));
        }
    }
}
