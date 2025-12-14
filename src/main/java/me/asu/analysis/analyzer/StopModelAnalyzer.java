package me.asu.analysis.analyzer;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;
/**
 * 止损 / 止盈合理性分析
 * 
 * 使用 ATR × 系数 与 Std 标准差模型判断交易质量
 * 
 * <pre>
 * 1）ATR 止损区（基础）
 * 合理止损 = ATR × 1.5 ~ 2.5
 * 
 * 如果真实止损：
 * 小于 ATR * 1 → 过紧，容易被扫损
 * 大于 ATR * 3 → 过松，收益风险比差
 * 
 * 2）基于标准差（σ）的止盈模型
 * 计算标准差（rolling std）：
 * σ = Std(close, 20)
 * 合理止盈 = σ × 2 ~ 3
 * </pre>
 */
public class StopModelAnalyzer {

    public static String analyze(Trade t, Candle c) {

        double atr = c.indicators.getOrDefault("atr", 0.0);
        double std = c.indicators.getOrDefault("std", 0.0);

        double stopDistance = Math.abs(t.openPrice - t.closePrice);

        StringBuilder sb = new StringBuilder();

        if (stopDistance < atr * 0.5)  sb.append("止损过紧;");
        if (stopDistance > atr * 3)    sb.append("止损过松;");
        if (t.pnl > 0 && t.pnl < std)  sb.append("止盈过早;");
        if (t.pnl > std * 4)           sb.append("优秀止盈;");

        return sb.toString();
    }
}
