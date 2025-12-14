package me.asu.analysis.analyzer;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;

/**
 * 规则 + ML 融合策略分类器
 */
public class StrategyHybridClassifier {

    public static String classify(String ruleTag, String mlTag) {

        // 若一致，直接返回
        if (ruleTag.equals(mlTag))
            return ruleTag;

        // 趋势类优先采用规则分类（更稳定）
        if (ruleTag.contains("趋势"))
            return ruleTag;

        // ML 判断为震荡 → 更可信
        if (mlTag.equals("震荡"))
            return "震荡";

        // 默认规则优先
        return ruleTag;
    }
}
