package me.asu.analysis.risk;

import me.asu.analysis.model.Candle;

import java.util.List;

public class MarketRegimeLabeler {

    public static MarketRegime label(List<Candle> candles, int idx) {

        Candle c = candles.get(idx);
        double ema20 = c.indicators.getOrDefault("ema20", c.close);
        double ema50 = c.indicators.getOrDefault("ema50", c.close);
        double atr = c.indicators.getOrDefault("atr", 0.0);
        double std = c.indicators.getOrDefault("std", 0.0);
        double macd = c.indicators.getOrDefault("macd", 0.0);
        String st = c.structureTag == null ? "" : c.structureTag;

        double range = c.high - c.low;

        // 异常波动：单根波动远超平均
        if (std > 0 && range > std * 4) {
            return MarketRegime.SPIKY;
        }

        // 多头趋势：EMA20>EMA50 + HH/HL + MACD>0
        if (ema20 > ema50 && macd > 0 && (st.contains("HH") || st.contains("HL"))) {
            return MarketRegime.TREND_UP;
        }

        // 空头趋势
        if (ema20 < ema50 && macd < 0 && (st.contains("LL") || st.contains("LH"))) {
            return MarketRegime.TREND_DOWN;
        }

        // 震荡：MACD 接近 0
        if (Math.abs(macd) < atr * 0.2) {
            // 低波动震荡
            if (atr < std * 0.7) {
                return MarketRegime.RANGE_LOW_VOL;
            } else {
                return MarketRegime.RANGE_HIGH_VOL;
            }
        }

        return MarketRegime.UNKNOWN;
    }
}
