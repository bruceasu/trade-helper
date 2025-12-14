package me.asu.analysis.index;

import me.asu.analysis.model.Candle;
import java.util.List;

/**
 * ATR 指标
 * TR = max(high-low, |high-prevClose|, |low-prevClose|)
 * ATR = TR 的 EMA(14)
 */
public class AtrCalculator {

    public static void compute(List<Candle> candles) {

        if (candles.size() < 2) return;

        double prevClose = candles.get(0).close;
        double atr = 0;
        double k = 2.0 / (14 + 1);

        for (int i = 0; i < candles.size(); i++) {
            Candle c = candles.get(i);

            double tr = Math.max(
                c.high - c.low,
                Math.max(
                    Math.abs(c.high - prevClose),
                    Math.abs(c.low - prevClose)
                )
            );

            if (i == 0) {
                atr = tr; // 初始化
            } else {
                atr = tr * k + atr * (1 - k);
            }

            c.indicators.put("atr", atr);
            prevClose = c.close;
        }
    }
}

/*
ATR 用于：

- 波动环境判断：高波动 vs 低波动
- 止损合理性（ATR × 系数）
- 策略分类（突破 vs 均值回归）
*/
