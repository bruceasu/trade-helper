package me.asu.analysis.analyzer;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;

/**
 * 自动识别交易类型
 */
public class StrategyRuleClassifier {

    public static String classify(Trade t, Candle c) {
    
        double ema20 = c.indicators.getOrDefault("ema20", 0.0);
        double ema50 = c.indicators.getOrDefault("ema50", 0.0);
        double macd = c.indicators.getOrDefault("macd", 0.0);
        String structure = c.structureTag;

        // 趋势多：EMA20 > EMA50 且结构 HH/HL
        if (ema20 > ema50 && structure.contains("HH"))
            return "趋势多";

        // 趋势空
        if (ema20 < ema50 && structure.contains("LL"))
            return "趋势空";

        // 均值回归
        if (Math.abs(macd) < c.indicators.get("atr") * 0.1)
            return "均值回归";

        // 突破（大动能）
        if (Math.abs(macd) > c.indicators.get("std") * 2)
            return "突破";

        // 简单规则分类
       double movement = c.close - c.open;
        if ("long".equalsIgnoreCase(t.side) && movement > 0) {
            return "动量";
        }
        if ("short".equalsIgnoreCase(t.side) && movement < 0) {
            return "动量";
        }

        // 小盈利，小亏损，但方向相反 → 均值回归
        if (Math.abs(t.pnl) < t.openPrice * 0.003) {
            return "均值回归";
        }

        // 波动较大 → 突破
        if (Math.abs(movement) > t.openPrice * 0.01) {
            return "突破";
        }

        return "其他";
    }
}