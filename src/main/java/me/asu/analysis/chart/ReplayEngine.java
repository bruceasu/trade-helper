package me.asu.analysis.chart;
import me.asu.analysis.model.Candle;
import me.asu.analysis.model.Trade;

import java.util.List;
import java.io.File;

/**
 * 重放行情 → 输出 PNG 序列
 * 支持逐根 K 线回放交易
 */
public class ReplayEngine {

    public static void replay(List<Candle> candles, List<Trade> trades, String outDir) throws Exception {

        new File(outDir).mkdirs();

        for (int i = 20; i < candles.size(); i++) { // 从 20 根开始避免指标未稳定

            List<Candle> sub = candles.subList(0, i);

            String file = outDir + String.format("/frame_%05d.png", i);

            OhlcChartBuilder.draw(sub, trades, file);

            System.out.println("Replay frame " + i + " saved");
        }
    }
}