package me.asu.analysis;

import java.util.List;
import java.util.Map;

import me.asu.analysis.analyzer.*;

import me.asu.analysis.chart.ReplayEngine;
import me.asu.analysis.loader.TickLoader;
import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Tick;
import me.asu.analysis.model.Trade;
import me.asu.analysis.chart.ChartUtils;
import me.asu.analysis.chart.OhlcChartBuilder;

import me.asu.analysis.loader.CandleLoader;
import me.asu.analysis.loader.TradeLoader;

import me.asu.analysis.index.IndicatorCalculator;
import me.asu.analysis.report.TemplateHtmlReportBuilder;


/**
 * 🎉 最终输出报告包含：
 * 📈 指标
 * <ul>
 * <li> EMA20 / EMA50 </li>
 * <li> MACD DIF/DEA/MACD </li>
 * <li> ATR 波动率 </li>
 * <li> 市场结构（双 HH/HL） </li>
 * <li> 入场效率（0~1） </li>
 * <li> 出场效率（0~1） </li>
 * </ul>
 * 🔥 情绪行为标记：
 * <ul>
 * <li>扛单</li>
 * <li>恐惧止盈</li>
 * <li>报复性加仓</li>
 * <li>FOMO</li>
 * </ul>
 * 🎯 策略分类：
 * <ul>
 * <li>动量</li>
 * <li>均值回归</li>
 * <li>突破</li>
 * <li>趋势反转</li>
 * <li>噪音单（非策略性）</li>
 * 
 * 📊 图表：
 * <ul>
 * <li>盈亏曲线</li>
 * <li>持仓时间分布</li>
 * </ul>
 * 🌐 HTML 报告内容：
 * <ul>
 * <li>策略表现总结</li>
 * <li>最危险时间段</li>
 * <li>最佳时间段</li>
 * <li>入场效率分布</li>
 * <li>情绪交易比例</li>
 * </ul>
 */
public class Main {

    public static void main(String[] args) throws Exception {
        // 1. ==== 加载 CSV ====
        System.out.println("加载 K 线数据...");
        List<Candle> candles = CandleLoader.load("data/EURUSD_1m.csv");

        System.out.println("加载 Tick 数据...");
        List<Tick> ticks = TickLoader.load("data/EURUSD_tick.csv");

        System.out.println("加载交易数据...");
        List<Trade> trades = TradeLoader.load("data/trades.csv");

        // 2. ==== 计算指标 ====
        IndicatorCalculator.macd(candles);
        IndicatorCalculator.atr(candles);
        IndicatorCalculator.ema(candles, 20, "ema20");
        IndicatorCalculator.ema(candles, 50, "ema50");
        IndicatorCalculator.marketStructure(candles);

        // 3. ==== 为每笔交易匹配对应 K 线并进行分析 ====
        // 添加策略标签、情绪标签
        System.out.println("分析交易记录...");
        for (int i = 0; i < trades.size(); i++) {
            Trade t = trades.get(i);
             // 找对应 K 线（按 openTime 对齐）
            Candle c = findCandleForTrade(t, candles);
            if (c == null) continue;

            // Entry / Exit 效率
            t.entryEfficiency = EntryExitEfficiency.entryEfficiency(t, c);
            t.exitEfficiency = EntryExitEfficiency.exitEfficiency(t, c);
            // 指标值快照
            t.macdValue = c.indicators.get("macd");
            t.atrValue = c.indicators.get("atr");
            // 滑点
            t.slippage = SlippageAnalyzer.compute(t, ticks);
            // 止损止盈分析
            t.stopAnalysis = StopModelAnalyzer.analyze(t, c);
            // 策略标签（规则）
            t.strategyRuleTag = StrategyRuleClassifier.classify(t, c);
            // ML 模型标签
            t.strategyMLTag = StrategyMLClassifier.classify(t, c);
            // 融合标签（最终）
            t.strategyHybridTag = StrategyHybridClassifier.classify(t.strategyRuleTag,  t.strategyMLTag);

            t.emotionTag = EmotionDetector.detect(t, trades.subList(0, i));
        }
        // 4. ==== 账户整体分析 ====
        Map<String, Object> summary = TradeAnalyzer.analyze(trades);
        // 时间段早/午/夜
        Map<String, Double> timeStats = TimePeriodAnalyzer.analyze(trades);

        // 5. ==== 生成图表 ====
        System.out.println("生成图表...");
        ChartUtils.generatePnLCurve(trades, "pnl_curve.png");
        ChartUtils.generateHoldingHistogram(trades, "holding_hist.png");
        ChartUtils.atrChart(candles, "atr_chart.png");
        ChartUtils.macdChart(candles, "macd_chart.png");
        OhlcChartBuilder.draw(candles, trades, "ohlc_full.png");

        // 6. ==== 生成 HTML 报告 ====
        System.out.println("生成 HTML 报告...");

         // 输出 HTML 报告
        // HtmlReportBuilder.build(trades, summary, periods, "report.html");
        TemplateHtmlReportBuilder.build("report.html", trades, summary, timeStats);

        // 7. ==== Replay（可选）====
        // System.out.println("生成 Replay PNG 序列...");
        // ReplayEngine.replay(candles, trades, "replay/");

        System.out.println("完成！已生成 report.html");
    }

    private static Candle findCandleForTrade(Trade t, List<Candle> candles) {
        return candles.stream()
                .filter(c -> c.timestamp.equals(t.openTime.withSecond(0).withNano(0)))
                .findFirst().orElse(null);
    }
}