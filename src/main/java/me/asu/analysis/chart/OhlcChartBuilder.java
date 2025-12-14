package me.asu.analysis.chart;

import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;
import org.jfree.chart.*;
import org.jfree.chart.axis.DateAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CombinedDomainXYPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.ValueMarker;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.*;
import org.jfree.data.xy.*;

import org.jfree.data.xy.OHLCDataset;
import org.jfree.data.xy.DefaultOHLCDataset;

import java.awt.*;
import java.io.File;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.jfree.chart.ChartUtils.saveChartAsPNG;

/**
 * 专业 K 线图构建器
 * 含：
 *  - OHLC K线
 *  - EMA20 / EMA50
 *  - MACD 子图
 *  - 买卖点标注（Triangle Up / Down）
 */
public class OhlcChartBuilder {

    /**
     * 主入口：生成完整 OHLC 图
     */
    public static void draw(List<Candle> candles, List<Trade> trades, String file) throws Exception {

        OHLCDataset ohlc = buildOhlcDataset(candles);
        XYDataset ema20 = buildLineDataset(candles, "ema20");
        XYDataset ema50 = buildLineDataset(candles, "ema50");

        // ==== 主图（K线 + EMA） ====
        NumberAxis priceAxis = new NumberAxis("Price");
        priceAxis.setAutoRangeIncludesZero(false);

        CandlestickRenderer candleRenderer = new CandlestickRenderer();
        candleRenderer.setAutoWidthMethod(CandlestickRenderer.WIDTHMETHOD_SMALLEST);

        XYPlot pricePlot = new XYPlot(ohlc, null, priceAxis, candleRenderer);

        // 加 EMA20 & EMA50
        pricePlot.setDataset(1, ema20);
        pricePlot.setRenderer(1, new XYLineAndShapeRenderer(true, false));
        pricePlot.setDataset(2, ema50);
        pricePlot.setRenderer(2, new XYLineAndShapeRenderer(true, false));

        // 买卖点标记
        addTradeMarkers(pricePlot, trades, candles);

        // ==== MACD 子图 ====
        XYDataset macdDataset = buildMacdDataset(candles);
        NumberAxis macdAxis = new NumberAxis("MACD");
        macdAxis.setAutoRangeIncludesZero(false);
        XYLineAndShapeRenderer macdRenderer = new XYLineAndShapeRenderer(true, false);

        XYPlot macdPlot = new XYPlot(macdDataset, null, macdAxis, macdRenderer);

        // ==== 合并到一个图 ====
        CombinedDomainXYPlot combined = new CombinedDomainXYPlot(
                new DateAxis("Time"));
        combined.add(pricePlot, 3);
        combined.add(macdPlot, 1);
        combined.setOrientation(PlotOrientation.VERTICAL);

        JFreeChart chart = new JFreeChart(
                "K线 + EMA + MACD",
                new Font("SansSerif", Font.BOLD, 14),
                combined,
                true);

        saveChartAsPNG(new File(file), chart, 1400, 800);
    }


    // === 构建 OHLC Dataset ===
    private static OHLCDataset buildOhlcDataset(List<Candle> candles) {
        int n = candles.size();
        Date[] dates = new Date[n];
        double[] opens = new double[n];
        double[] highs = new double[n];
        double[] lows = new double[n];
        double[] closes = new double[n];
        double[] volumes = new double[n];

        List<OHLCDataItem> list = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            Candle c = candles.get(i);
            Date date = Date.from(c.timestamp.atZone(ZoneId.systemDefault()).toInstant());
            list.add(new OHLCDataItem(date, c.open, c.high, c.low,  c.close, c.volume));
        }
        OHLCDataItem[] items = list.toArray(new OHLCDataItem[0]);
        return new DefaultOHLCDataset("OHLC", items);
    }


    // === 构建 EMA Dataset ===
    private static XYDataset buildLineDataset(List<Candle> candles, String key) {

        XYSeries series = new XYSeries(key);

        for (int i = 0; i < candles.size(); i++) {
            Candle c = candles.get(i);
            Double v = c.indicators.get(key);
            if (v != null) series.add(i, v);
        }

        XYSeriesCollection col = new XYSeriesCollection();
        col.addSeries(series);
        return col;
    }


    // === 构建 MACD Dataset ===
    private static XYDataset buildMacdDataset(List<Candle> candles) {

        XYSeries dif = new XYSeries("DIF");
        XYSeries dea = new XYSeries("DEA");

        for (int i = 0; i < candles.size(); i++) {
            Candle c = candles.get(i);
            dif.add(i, c.indicators.getOrDefault("dif", 0.0));
            dea.add(i, c.indicators.getOrDefault("dea", 0.0));
        }

        XYSeriesCollection col = new XYSeriesCollection();
        col.addSeries(dif);
        col.addSeries(dea);

        return col;
    }


    // === 买卖点标记 ===
    private static void addTradeMarkers(XYPlot plot, List<Trade> trades, List<Candle> candles) {

        for (Trade t : trades) {

            // 找到开仓点对应索引
            int idx = findCandleIndex(candles, t.openTime);
            if (idx < 0) continue;

            ValueMarker marker = new ValueMarker(idx);
            marker.setPaint(t.side.equals("long") ? Color.GREEN : Color.RED);
            marker.setStroke(new BasicStroke(1.5f));
            plot.addDomainMarker(marker);
        }
    }

    private static int findCandleIndex(List<Candle> candles, LocalDateTime ts) {

        LocalDateTime ts0 = ts.withSecond(0).withNano(0);

        for (int i = 0; i < candles.size(); i++) {
            if (candles.get(i).timestamp.equals(ts0))
                return i;
        }
        return -1;
    }
}