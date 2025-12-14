package me.asu.analysis.model;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 一笔完整交易（开仓 + 平仓）
 * 对应 trades.csv 里的记录
 */
public class Trade {

    // 原始交易信息（从 CSV 读取）
    public LocalDateTime openTime;
    public LocalDateTime closeTime;
    public String symbol;     // EURUSD / GBPUSD / USDJPY ...
    public String side;       // "long" or "short"
    public double openPrice;
    public double closePrice;
    public double volume;     // 外汇手数对应的单位量（例如 10_000）

    // 基础统计字段
    public double pnl;            // 盈亏金额
    public double pnlRatio;       // 盈亏率（相对仓位价值）
    public long holdingMinutes;   // 持仓时间（分钟）

    // 滑点（基于 Tick 行情计算）
    public double slippage;       // 实际成交价 - 记录中的 openPrice

    // 入场 / 出场效率（0~1，越接近 1 越靠近波动高位）
    public double entryEfficiency;
    public double exitEfficiency;

    // 当时对应的指标值快照（方便分析）
    public Double macdValue;      // 对应开仓那根 K 的 MACD
    public Double atrValue;       // 对应开仓那根 K 的 ATR

    // 止损 / 止盈合理性分析结果（文字标签）
    public String stopAnalysis;   // "止损过紧;止盈过早;..."

    // 策略标签
    public String strategyRuleTag;    // 规则引擎打的标签
    public String strategyMLTag;      // ML 分类器打的标签
    public String strategyHybridTag;  // 规则 + ML 融合之后的最终标签

    // 情绪标签（FOMO / 恐惧止盈 / 报复性加仓 / 扛单 ...）
    public String emotionTag;

    /**
     * 方便调用：根据原始字段计算 pnl / pnlRatio / holdingMinutes
     */
    public void computeBasic() {
        // 盈亏金额
        if ("long".equalsIgnoreCase(side)) {
            pnl = (closePrice - openPrice) * volume;
        } else {
            pnl = (openPrice - closePrice) * volume;
        }

        // 盈亏率（相对开仓名义价值）
        double notional = openPrice * volume;
        if (notional != 0) {
            pnlRatio = pnl / notional;
        } else {
            pnlRatio = 0;
        }

        // 持仓时间（分钟）
        if (openTime != null && closeTime != null) {
            holdingMinutes = Duration.between(openTime, closeTime).toMinutes();
        } else {
            holdingMinutes = 0;
        }
    }

    @Override
    public String toString() {
        return "Trade{" +
                "openTime=" + openTime +
                ", closeTime=" + closeTime +
                ", symbol='" + symbol + '\'' +
                ", side='" + side + '\'' +
                ", openPrice=" + openPrice +
                ", closePrice=" + closePrice +
                ", volume=" + volume +
                ", pnl=" + pnl +
                ", pnlRatio=" + pnlRatio +
                ", holdingMinutes=" + holdingMinutes +
                ", slippage=" + slippage +
                ", entryEfficiency=" + entryEfficiency +
                ", exitEfficiency=" + exitEfficiency +
                ", strategyHybridTag='" + strategyHybridTag + '\'' +
                ", emotionTag='" + emotionTag + '\'' +
                '}';
    }
}

