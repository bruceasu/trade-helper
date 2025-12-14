package me.asu.analysis.risk;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Position;
import me.asu.analysis.model.Tick;

import java.time.LocalDateTime;
import java.util.List;
import java.util.function.Consumer;

/**
 * 实时风控助手（RealTimeTradingAssistant）
 * -----------------------------------------
 * 统一集成：
 *   - 实时盈亏更新
 *   - 自动移动止损（Trailing Stop）
 *   - 风险预警（Risk Engine）
 *   - 实时策略信号（Strategy Signal Engine）
 *   - K线匹配与指标读取（ATR/MACD/结构/EMA）
 *
 * 典型使用方式：
 *   assistant.onTick(tick);
 *
 * 可升级为：
 *   - 实盘 WebSocket 接入
 *   - 实时 GUI 看板
 *   - 自动化交易策略
 */
public class RealTimeTradingAssistant {

    private final Position position;
    private final List<Candle> candles;
    private final MarketRegimeModel regimeModel;   // 新增：ML 模型

    private Candle lastCandleForSignal = null;

    // 可选：把预警和信号输出交给外部（日志 / UI / 推送）
    private Consumer<String> outputHandler = System.out::println;


    public RealTimeTradingAssistant(Position pos, List<Candle> candles, MarketRegimeModel model) {
        this.position = pos;
        this.candles = candles;
        this.regimeModel = model;
    }

    public void setOutputHandler(Consumer<String> handler) {
        this.outputHandler = handler;
    }

    public RealTimeTradingAssistant(Position pos, List<Candle> candles) {
        this.position = pos;
        this.candles = candles;
        this.regimeModel = MarketRegimeTrainer.train(candles);
    }

    /** 根据 Tick 时间找到对应 K 线 */
    private Candle getCandleAt(LocalDateTime ts) {
        LocalDateTime m = ts.withSecond(0).withNano(0);
        for (Candle c : candles) {
            if (c.timestamp.equals(m)) return c;
        }
        return candles.get(candles.size() - 1);
    }

   
    public void onTick(Tick tick) {

        position.updatePnl(tick.bid, tick.ask);

        Candle currCandle = getCandleAt(tick.timestamp);
        double atr = currCandle.indicators.getOrDefault("atr", 0.0);
        double macd = currCandle.indicators.getOrDefault("macd", 0.0);
        String structure = currCandle.structureTag == null ? "" : currCandle.structureTag;

        TrailingStopModule.updateTrailingStop(position, tick.bid, atr);

        RealTimeRiskEngine.Alert alert =
                RealTimeRiskEngine.evaluate(position, atr, macd, structure);

        outputHandler.accept(String.format(
                "\n[Tick %s] Bid=%.5f PnL=%.2f Peak=%.2f StopSuggested=%s",
                tick.timestamp,
                tick.bid,
                position.pnlNow,
                position.pnlPeak,
                position.recommendedStopLoss == null ? "-" :
                        String.format("%.5f", position.recommendedStopLoss)
        ));

        if (alert.level != RealTimeRiskEngine.AlertLevel.NONE) {
            outputHandler.accept("⚠ 风险预警: " + alert.level + " → " + alert.msg);
        }

        // K 线切换时：
        if (lastCandleForSignal == null ||
                !lastCandleForSignal.timestamp.equals(currCandle.timestamp)) {

            // 1. ML 行情 regime 识别
            RegimeFeatureExtractor.Feature f =
                    RegimeFeatureExtractor.extract(candles, findIndex(currCandle));
            MarketRegime regime = regimeModel.classify(f);
            outputHandler.accept("📊 行情状态(ML): " + regime);

            // 2. 策略信号（可以看 regime 决定是否输出）
            StrategySignalEngine.Signal sig =
                    StrategySignalEngine.detect(lastCandleForSignal, currCandle);

            if (sig.type != StrategySignalEngine.SignalType.NONE) {
                // 简单示例：在 RANGE_LOW_VOL 下弱化突破信号
                if ((regime == MarketRegime.RANGE_LOW_VOL || regime == MarketRegime.RANGE_HIGH_VOL)
                        && (sig.type == StrategySignalEngine.SignalType.BREAKOUT_LONG
                        || sig.type == StrategySignalEngine.SignalType.BREAKOUT_SHORT)) {
                    outputHandler.accept("📡 策略信号(弱化,震荡市): " + sig.type + " → " + sig.message);
                } else {
                    outputHandler.accept("📡 策略信号: " + sig.type + " → " + sig.message);
                }
            }

            lastCandleForSignal = currCandle;
        }
    }

    private int findIndex(Candle c) {
        for (int i = 0; i < candles.size(); i++) {
            if (candles.get(i) == c) return i;
        }
        return candles.size() - 1;
    }
}