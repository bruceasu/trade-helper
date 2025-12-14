package me.asu.analysis.index;

import me.asu.analysis.model.Candle;
import java.util.List;

/**
 * 计算 EMA
 * 用于：
 *  - EMA20 / EMA50 趋势分析
 *  - MACD 的 EMA12 / EMA26
 */
public class EmaCalculator {

    public static void compute(List<Candle> candles, int period, String key) {

        if (candles.isEmpty()) return;

        double k = 2.0 / (period + 1);
        double ema = candles.get(0).close; // 初始值用 close

        for (int i = 0; i < candles.size(); i++) {
            Candle c = candles.get(i);
            ema = c.close * k + ema * (1 - k);
            c.indicators.put(key, ema);
        }
    }
}
