package me.asu.anlyzer;

import java.io.FileWriter;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {

        String input = "trades.csv";
        String output = "trade_analysis.csv";
        String summaryFile = "summary.txt";

        List<Trade> trades = CsvUtils.readTrades(input);

        // 输出分析表格
        FileWriter fw = new FileWriter(output);
        fw.write("date_open,date_close,symbol,side,price_open,price_close,volume,pnl,pnl_ratio,holding_minutes,result\n");

        for (Trade t : trades) {
            fw.write(String.format(
                    "%s,%s,%s,%s,%.2f,%.2f,%.4f,%.2f,%.4f,%d,%s\n",
                    t.dateOpen, t.dateClose, t.symbol, t.side,
                    t.priceOpen, t.priceClose, t.volume,
                    t.pnl, t.pnlRatio, t.holdingMinutes, t.result
            ));
        }
        fw.close();

        // 自动分析
        Map<String, Object> report = TradeAnalyzer.analyze(trades);

        FileWriter summary = new FileWriter(summaryFile);
        summary.write("=== 自动交易分析报告 ===\n\n");
        summary.write("总盈亏: " + report.get("totalPnl") + "\n");
        summary.write("胜率: " + ((double) report.get("winRate") * 100) + "%\n");
        summary.write("平均盈利: " + report.get("avgWin") + "\n");
        summary.write("平均亏损: -" + report.get("avgLoss") + "\n");
        summary.write("盈亏比(RRR): " + report.get("rrr") + "\n");
        summary.write("最大盈利: " + report.get("maxWin") + "\n");
        summary.write("最大亏损: " + report.get("maxLoss") + "\n");
        summary.write("最大连亏次数: " + report.get("maxConsecutiveLoss") + "\n");
        summary.write("亏损最多的品种: " + report.get("worstSymbol") + "\n");
        summary.close();

        System.out.println("分析完成！");
        System.out.println("生成文件: " + output);
        System.out.println("报告文件: " + summaryFile);
    }
}
