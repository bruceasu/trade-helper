package me.asu.analysis.risk;
import java.util.List;

import me.asu.analysis.index.IndicatorCalculator;
import me.asu.analysis.loader.CandleLoader;
import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Position;

public class RiskRun {

    public static void main(String[] args) throws Exception {

        // ▼ 1. 加载 1m Candle（用于 ATR/MACD/结构）
        List<Candle> candles = CandleLoader.load("data/EURUSD_1m_sample.csv");

        // ▼ 2. 计算指标
        IndicatorCalculator.macd(candles);
        IndicatorCalculator.atr(candles);
        IndicatorCalculator.ema(candles, 20, "ema20");
        IndicatorCalculator.ema(candles, 50, "ema50");
        IndicatorCalculator.marketStructure(candles);

        // ▼ 3. 准备持仓（模拟一笔多单）
        Position pos = new Position("EURUSD", "long",
                1.10000, 10000);
       // 初始化建议止损（可选）
        Candle first = candles.get(0);
        TrailingStopModule.initStopLoss(pos, first.indicators.get("atr"));

        // 3. 创建风控助手
        RealTimeTradingAssistant assistant = new RealTimeTradingAssistant(pos, candles);

        // 定义输出处理（你也可以改成写入日志 / 前端推送）
        assistant.setOutputHandler(System.out::println);

        // ▼ 4. 用历史 Tick 回放模拟实时
        TickReplayPlayer.replay(
                "data/EURUSD_tick_sample.csv",
                assistant::onTick,
                300    // 每个 tick 间隔 300ms
        );
    }
}