package me.asu.analysis.analyzer;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;
import java.util.List;

/**
 * 入场 & 出场效率
 * 
 * 区间位置归一化到 0~1
 * 
 * 入场效率（Entry Efficiency）：
 * 
 * // 买的位置在这一段波动区间中是否偏好？
 * entry_eff = (open_price - entry_price) / (high - low)
 * 
 * // 出场效率（Exit Efficiency）：
 * exit_eff = (close_price - low) / (high - low)
 * 
 * // 用于评估：
 * // - 止盈点是早了还是晚了？
 * // - 止损点是否合理？
 */
public class EntryExitEfficiency {

    public static double entryEfficiency(Trade t, Candle c) {
        double range = c.high - c.low;
        if (range == 0) return 0.5;

        return (t.openPrice - c.low) / range;
    }

    public static double exitEfficiency(Trade t, Candle c) {
        double range = c.high - c.low;
        if (range == 0) return 0.5;

        return (t.closePrice - c.low) / range;
    }
}
