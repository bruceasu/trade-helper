package me.asu.analysis.index;

import me.asu.analysis.model.Candle;
import java.util.List;

/**
 * 技术指标计算器
 * <ol>
 * <li> EMA（趋势指标）  </li>
 * <li> MACD（趋势动能） </li>
 * <li> ATR（波动率指标）</li>
 * </ol>
 */
public class IndicatorCalculator {

    // -------------------------
    // 计算 EMA
    // -------------------------
    public static void ema(List<Candle> candles, int period, String fieldName) {
        EmaCalculator.compute(candles, period, fieldName);
    }


    // -------------------------
    // MACD = DIF - DEA
    // -------------------------
    public static void macd(List<Candle> candles) {
        MacdCalculator.compute(candles);
    }


    // -------------------------
    // ATR = EMA(TR, 14)
    // -------------------------
    public static void atr(List<Candle> candles) {
        AtrCalculator.compute(candles);
    }
    
    // -------------------------
    // 标准差
    // -------------------------
    public static void std(List<Candle> candles, int period) {
        StdCalculator.compute(candles, period);
    }

    // -------------------------
    // 市场结构
    // -------------------------
    public static void marketStructure(List<Candle> candles) {
        MarketStructureCalculator.compute(candles);
    }
}