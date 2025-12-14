package me.asu.analysis.risk;

import me.asu.analysis.model.Position;

/**
 * 跟踪止损模块
 *
 * 根据当前持仓的浮盈情况和 ATR 波动率，动态调整推荐止损位
 *
 */
public class TrailingStopModule {

    // 初始止损倍率（可调）
    private static final double INITIAL_ATR_MULT = 1.5;
    // 强力追踪时，离最佳价多少 ATR（越小越紧）
    private static final double TRAIL_ATR_MULT = 1.0;

    /**
     * 初始化止损（在刚开仓时调用，可选）
     */
    public static void initStopLoss(Position pos, double atrAtEntry) {
        if (atrAtEntry <= 0) return;

        if ("long".equalsIgnoreCase(pos.side)) {
            pos.stopLossPrice = pos.openPrice - atrAtEntry * INITIAL_ATR_MULT;
        } else {
            pos.stopLossPrice = pos.openPrice + atrAtEntry * INITIAL_ATR_MULT;
        }
    }

    /**
     * 根据当前 ATR & Tick 价格，更新推荐止损位
     * - 只会收紧，不会放宽
     */
    public static void updateTrailingStop(Position pos, double lastPrice, double atr) {

        if (atr <= 0) return;

        // 根据 pnlPeak 反推“历史最佳价”
        double bestPrice;
        if ("long".equalsIgnoreCase(pos.side)) {
            // pnlPeak = (bestPrice - openPrice) * volume
            bestPrice = pos.openPrice + pos.pnlPeak / pos.volume;
        } else {
            bestPrice = pos.openPrice - pos.pnlPeak / pos.volume;
        }

        // 尚未产生正向盈利，不追踪
        if (pos.pnlPeak <= 0) {
            return;
        }

        // 分阶段策略：当前浮盈换算成 ATR 倍数
        double pnlInAtr = pos.pnlNow / (atr * pos.volume);

        double candidateStop;

        if ("long".equalsIgnoreCase(pos.side)) {

            // 盈利 < 0.5 ATR：不动
            if (pnlInAtr < 0.5) {
                return;
            }
            // 0.5 ~ 1.5 ATR：收紧一点，减少回撤，但不保证保本
            else if (pnlInAtr < 1.5) {
                candidateStop = pos.openPrice - 0.3 * atr;
            }
            // 1.5 ~ 3 ATR：至少保本或小赚
            else if (pnlInAtr < 3.0) {
                candidateStop = pos.openPrice + 0.3 * atr;
            }
            // > 3 ATR：强力追踪，追随最佳价 - TRAIL_ATR_MULT * ATR
            else {
                candidateStop = bestPrice - TRAIL_ATR_MULT * atr;
            }

            // 不允许止损价高于当前价格 - 一点缓冲
            double maxStop = lastPrice - 0.2 * atr;
            candidateStop = Math.min(candidateStop, maxStop);

            // 推荐止损只能上调不能下调
            if (pos.recommendedStopLoss == null) {
                pos.recommendedStopLoss = candidateStop;
            } else {
                pos.recommendedStopLoss = Math.max(pos.recommendedStopLoss, candidateStop);
            }

        } else { // short

            if (pnlInAtr < 0.5) {
                return;
            } else if (pnlInAtr < 1.5) {
                candidateStop = pos.openPrice + 0.3 * atr;
            } else if (pnlInAtr < 3.0) {
                candidateStop = pos.openPrice - 0.3 * atr;
            } else {
                candidateStop = bestPrice + TRAIL_ATR_MULT * atr;
            }

            double minStop = lastPrice + 0.2 * atr;
            candidateStop = Math.max(candidateStop, minStop);

            if (pos.recommendedStopLoss == null) {
                pos.recommendedStopLoss = candidateStop;
            } else {
                pos.recommendedStopLoss = Math.min(pos.recommendedStopLoss, candidateStop);
            }
        }
    }
}