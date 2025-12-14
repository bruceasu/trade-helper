package me.asu.analysis.index;

import me.asu.analysis.model.Candle;
import java.util.List;

/**
 * MACD 指标
 * DIF = EMA12 - EMA26
 * DEA = DIF 的 EMA9
 * MACD = DIF - DEA
 */
public class MacdCalculator {

    public static void compute(List<Candle> candles) {

        // 先算 ema12 / ema26
        EmaCalculator.compute(candles, 12, "ema12");
        EmaCalculator.compute(candles, 26, "ema26");

        // DIF
        for (Candle c : candles) {
            double dif = c.indicators.get("ema12") - c.indicators.get("ema26");
            c.indicators.put("dif", dif);
        }

        // DEA = DIF 的 EMA(9)
        double k = 2.0 / (9 + 1);
        double dea = candles.get(0).indicators.get("dif");

        for (Candle c : candles) {
            double dif = c.indicators.get("dif");
            dea = dif * k + dea * (1 - k);
            c.indicators.put("dea", dea);
            c.indicators.put("macd", dif - dea); // 柱状图
        }
    }
}
