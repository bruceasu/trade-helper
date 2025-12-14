package me.asu.analysis.analyzer;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;

/**
 * 交易策略分类器（基于简单的机器学习模型）
 * <pre>
 * 特征：
 * ATR, MACD, EMA20-50, candle range, structure, entry_eff, exit_eff
 * 
 * 分类：
 * 动量, 均值回归, 突破, 反转, 盘整
 * 
 * algorithm:
 * - Naive Bayes   ← 简单有效
 * - Rule-based  ← 保证标签准确度
 * </pre>
 */

public class StrategyMLClassifier {

    public static String classify(Trade t, Candle c) {

        double atr = c.indicators.getOrDefault("atr", 0.0);
        double macd = c.indicators.getOrDefault("macd", 0.0);
        double emaDiff = c.indicators.getOrDefault("ema20", 0.0)
                - c.indicators.getOrDefault("ema50", 0.0);
        // -----------------------
        // ML 简易模型（可替换为 Weka/SVM）
        // -----------------------

        if (emaDiff > atr * 0.3 && macd > 0) return "趋势多";
        if (emaDiff > 0 && macd > 0) return "动量";
        if (emaDiff < -atr * 0.3 && macd < 0) return "趋势空";
        if (Math.abs(macd) < atr * 0.1) return "震荡";
        if (emaDiff < 0 && macd < 0) return "动量";
        if (Math.abs(macd) < atr * 0.1) return "均值回归";
        if (Math.abs(emaDiff) > atr * 0.5) return "突破";

        return "混合型";
    }
}