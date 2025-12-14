package me.asu.analysis.risk;
import me.asu.analysis.model.Candle;
/**
 * 策略信号识别引擎
 *
 * 根据最新的 K 线数据和技术指标，识别潜在的交易信号
 */
public class StrategySignalEngine {

    public enum SignalType {
        NONE,
        LONG_TREND_ENTRY,
        SHORT_TREND_ENTRY,
        BREAKOUT_LONG,
        BREAKOUT_SHORT,
        MEAN_REVERSION_BUY,
        MEAN_REVERSION_SELL,
        EXIT_WEAK_MOMENTUM
    }

    public static class Signal {
        public SignalType type;
        public String message;

        public Signal(SignalType type, String message) {
            this.type = type;
            this.message = message;
        }
    }

    public static Signal detect(Candle prev, Candle curr) {

        if (prev == null || curr == null) {
            return new Signal(SignalType.NONE, "无");
        }

        double ema20Prev = prev.indicators.getOrDefault("ema20", 0.0);
        double ema50Prev = prev.indicators.getOrDefault("ema50", 0.0);
        double ema20 = curr.indicators.getOrDefault("ema20", 0.0);
        double ema50 = curr.indicators.getOrDefault("ema50", 0.0);
        double macd = curr.indicators.getOrDefault("macd", 0.0);
        double atr = curr.indicators.getOrDefault("atr", 0.0);
        double std = curr.indicators.getOrDefault("std", 0.0);
        String structure = curr.structureTag == null ? "" : curr.structureTag;

        double body = curr.close - curr.open;
        double range = curr.high - curr.low;
        double bodyRatio = (range > 0) ? Math.abs(body) / range : 0;

        // ---------- 1. 趋势入场：EMA 金叉/死叉 + MACD 同向 ----------

        // 多头趋势入场：EMA20 上穿 EMA50 + MACD>0 + 结构有 HH
        if (ema20Prev <= ema50Prev && ema20 > ema50 && macd > 0 && structure.contains("HH")) {
            return new Signal(
                    SignalType.LONG_TREND_ENTRY,
                    "EMA20 金叉 EMA50 + MACD>0 + HH 结构，考虑顺势做多。");
        }

        // 空头趋势入场：EMA20 下穿 EMA50 + MACD<0 + 结构有 LL
        if (ema20Prev >= ema50Prev && ema20 < ema50 && macd < 0 && structure.contains("LL")) {
            return new Signal(
                    SignalType.SHORT_TREND_ENTRY,
                    "EMA20 死叉 EMA50 + MACD<0 + LL 结构，考虑顺势做空。");
        }

        // ---------- 2. 突破信号：大实体 K + 超过 ATR ----------

        // 向上突破：实体阳线 > 0.7 区间，且区间 > 1.5 ATR
        if (body > 0 && bodyRatio > 0.7 && range > 1.5 * atr) {
            return new Signal(
                    SignalType.BREAKOUT_LONG,
                    "大阳线突破（实体占比高 & 波动 > 1.5 ATR），可视为向上突破信号。");
        }

        // 向下突破
        if (body < 0 && bodyRatio > 0.7 && range > 1.5 * atr) {
            return new Signal(
                    SignalType.BREAKOUT_SHORT,
                    "大阴线突破（实体占比高 & 波动 > 1.5 ATR），可视为向下突破信号。");
        }

        // ---------- 3. 均值回归信号：价格偏离 EMA 太多，但 MACD 不强 ----------

        double distFromEma = curr.close - ema20;
        if (Math.abs(distFromEma) > 2 * std && Math.abs(macd) < 0.5 * atr) {

            // 价格远高于均线 → 考虑做反向空
            if (distFromEma > 0) {
                return new Signal(
                        SignalType.MEAN_REVERSION_SELL,
                        "价格远高于均线且动能不强，考虑高位做空（均值回归）。");
            } else {
                return new Signal(
                        SignalType.MEAN_REVERSION_BUY,
                        "价格远低于均线且动能不强，考虑低位做多（均值回归）。");
            }
        }

        // ---------- 4. 动能衰减：提示出场 ----------

        // 当前 MACD 明显减弱，且上一根 MACD 绝对值更大 → 衰减
        double macdPrev = prev.indicators.getOrDefault("macd", 0.0);
        if (Math.abs(macdPrev) > Math.abs(macd) && Math.abs(macdPrev) > 0.5 * atr) {
            return new Signal(
                    SignalType.EXIT_WEAK_MOMENTUM,
                    "MACD 动能明显衰减，当前趋势可能进入尾段，适合逐步止盈。");
        }

        return new Signal(SignalType.NONE, "无明显信号");
    }
}
