package me.asu.analysis.risk;

import me.asu.analysis.model.Candle;
import java.util.List;

public class RegimeFeatureExtractor {

    public static class Feature {
        public double trendStrength;   // 趋势强度
        public double volatility;      // 波动率相对均值
        public double directionality;  // 方向性（实体占区间比例）
        public double macdNorm;        // MACD 标准化
        public double structureScore;  // 结构分数
    }

    /**
     * 计算过去 N 根 ATR 的均值，用于归一化
     */
    private static double avgAtr(List<Candle> candles, int idx, int lookback) {
        int start = Math.max(0, idx - lookback + 1);
        int end = idx;
        double sum = 0;
        int count = 0;
        for (int i = start; i <= end; i++) {
            Double atr = candles.get(i).indicators.get("atr");
            if (atr != null && atr > 0) {
                sum += atr;
                count++;
            }
        }
        return count > 0 ? sum / count : 0.0;
    }

    /**
     * 为某根 K 线提取特征
     */
    public static Feature extract(List<Candle> candles, int idx) {

        Candle c = candles.get(idx);
        Feature f = new Feature();

        double ema20 = c.indicators.getOrDefault("ema20", c.close);
        double ema50 = c.indicators.getOrDefault("ema50", c.close);
        double atr = c.indicators.getOrDefault("atr", 0.0);
        double macd = c.indicators.getOrDefault("macd", 0.0);
        double std = c.indicators.getOrDefault("std", 0.0);
        double atrAvg = avgAtr(candles, idx, 20);

        // 1. 趋势强度：EMA 差距 / ATR
        if (atr > 0) {
            f.trendStrength = (ema20 - ema50) / atr;
        } else {
            f.trendStrength = 0;
        }

        // 2. 波动率：ATR 相对均值
        if (atrAvg > 0) {
            f.volatility = atr / atrAvg;
        } else {
            f.volatility = 1.0;
        }

        // 3. 方向性：实体占区间比例
        double body = c.close - c.open;
        double range = c.high - c.low;
        if (range > 0) {
            f.directionality = Math.abs(body) / range;
        } else {
            f.directionality = 0;
        }

        // 4. MACD 标准化
        if (atr > 0) {
            f.macdNorm = macd / atr;
        } else {
            f.macdNorm = 0;
        }

        // 5. 市场结构评分（简单版）
        String s = c.structureTag == null ? "" : c.structureTag;
        double score = 0;
        if (s.contains("HH")) score += 1;
        if (s.contains("HL")) score += 0.5;
        if (s.contains("LH")) score -= 0.5;
        if (s.contains("LL")) score -= 1;
        f.structureScore = score;

        return f;
    }

    /** 把特征转成向量，方便做距离计算 */
    public static double[] toVector(Feature f) {
        return new double[] {
                f.trendStrength,
                f.volatility,
                f.directionality,
                f.macdNorm,
                f.structureScore
        };
    }

    public static double distance(double[] a, double[] b) {
        double sum = 0;
        for (int i = 0; i < a.length; i++) {
            double d = a[i] - b[i];
            sum += d * d;
        }
        return Math.sqrt(sum);
    }
}
