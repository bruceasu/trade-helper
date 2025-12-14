package me.asu.analysis.model;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 1 分钟 K 线数据
 * 对应 EURUSD_1m.csv 之类的文件
 */
public class Candle {

    // 时间（建议用 UTC 或你的交易服务器时间）
    public LocalDateTime timestamp;

    // K 线基本数据
    public double open;
    public double high;
    public double low;
    public double close;
    public long volume;  // 对外汇来说通常是 tick 数

    /**
     * 各种技术指标统一放在这里：
     *  - ema12, ema26, ema20, ema50
     *  - dif, dea, macd
     *  - atr
     *  - std（标准差）
     *  - 其他扩展的都可以塞这里
     */
    public Map<String, Double> indicators = new HashMap<>();

    /**
     * 市场结构标签，比如：
     *  - "HH;HL;"  上升结构
     *  - "LH;LL;"  下降结构
     *  - 混合则两个都有
     */
    public String structureTag;

    @Override
    public String toString() {
        return "Candle{" +
                "timestamp=" + timestamp +
                ", ohlc=" + open + "/" + high + "/" + low + "/" + close +
                ", volume=" + volume +
                ", structureTag='" + structureTag + '\'' +
                '}';
    }
}
