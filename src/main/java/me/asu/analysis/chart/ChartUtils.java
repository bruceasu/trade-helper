package me.asu.analysis.chart;

/**
 * 亏曲线 + 持仓分布图
 */
import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.statistics.HistogramDataset;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;

import java.io.File;
import java.util.List;

import static org.jfree.chart.ChartUtils.saveChartAsPNG;

public class ChartUtils {

    public static void generatePnLCurve(List<Trade> trades, String file) throws Exception {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        double cumulative = 0;
        int index = 1;

        for (Trade t : trades) {
            cumulative += t.pnl;
            dataset.addValue(cumulative, "Equity", String.valueOf(index++));
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "盈亏曲线", "交易序号", "累计盈亏", dataset);

        saveChartAsPNG(new File(file), chart, 900, 500);
    }


    public static void generateHoldingHistogram(List<Trade> trades, String file) throws Exception {
        HistogramDataset dataset = new HistogramDataset();

        double[] values = trades.stream()
                .mapToDouble(t -> t.holdingMinutes)
                .toArray();

        dataset.addSeries("持仓时间", values, 20);

        JFreeChart chart = ChartFactory.createHistogram(
                "持仓时间分布", "分钟", "频次", dataset);

        saveChartAsPNG(new File(file), chart, 900, 500);
    }
    
    /** ATR 曲线 */
    public static void atrChart(List<Candle> candles, String file) throws Exception {
        XYSeries series = new XYSeries("ATR");
        for (int i = 0; i < candles.size(); i++) {
            double atr = candles.get(i).indicators.getOrDefault("atr", 0.0);
            series.add(i, atr);
        }
        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createXYLineChart(
                "ATR 波动率", "Index", "ATR", dataset);
        saveChartAsPNG(new File(file), chart, 900, 500);
    }

    /** MACD 柱状图（只画 MACD 值） */
    public static void macdChart(List<Candle> candles, String file) throws Exception {
        XYSeries series = new XYSeries("MACD");
        for (int i = 0; i < candles.size(); i++) {
            double macd = candles.get(i).indicators.getOrDefault("macd", 0.0);
            series.add(i, macd);
        }
        XYSeriesCollection dataset = new XYSeriesCollection(series);
        JFreeChart chart = ChartFactory.createXYLineChart(
                "MACD 柱状图", "Index", "MACD", dataset);
        saveChartAsPNG(new File(file), chart, 900, 500);
    }
}