package me.asu.analysis.report;
import me.asu.analysis.model.Trade;
import java.io.FileWriter;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class TemplateHtmlReportBuilder {

    private static final DecimalFormat DF2 = new DecimalFormat("0.00");
    private static final DecimalFormat DF4 = new DecimalFormat("0.0000");
    private static final DecimalFormat DF_PCT = new DecimalFormat("0.00%");

    public static void build(
            String outFile,
            List<Trade> trades,
            Map<String, Object> summary,
            Map<String, Double> timeStats
    ) throws Exception {

        // 读模板
        String template = loadTemplate("/report_template.html");

        // 构建各块 HTML 片段
        String summaryBlock = buildSummaryBlock(summary);
        String timeBlock = buildTimeBlock(timeStats);
        Map<String, Integer> strategyCount = new HashMap<>();
        Map<String, Integer> emotionCount = new HashMap<>();
        for (Trade t : trades) {
            if (t.strategyHybridTag != null && !t.strategyHybridTag.isEmpty()) {
                strategyCount.merge(t.strategyHybridTag, 1, Integer::sum);
            }
            if (t.emotionTag != null && !t.emotionTag.isEmpty()) {
                for (String tag : t.emotionTag.split(";")) {
                    String k = tag.trim();
                    if (!k.isEmpty()) emotionCount.merge(k, 1, Integer::sum);
                }
            }
        }
        String strategyBlock = buildStrategyBlock(strategyCount);
        String emotionBlock = buildEmotionBlock(emotionCount);
        String tableBlock = buildTableBlock(trades);

        // 替换占位符
        String html = template
                .replace("{{SUMMARY_BLOCK}}", summaryBlock)
                .replace("{{TIME_BLOCK}}", timeBlock)
                .replace("{{STRATEGY_BLOCK}}", strategyBlock)
                .replace("{{EMOTION_BLOCK}}", emotionBlock)
                .replace("{{TABLE_BLOCK}}", tableBlock);

        // 写出
        try (FileWriter fw = new FileWriter(outFile)) {
            fw.write(html);
        }
    }

    private static String loadTemplate(String path) throws Exception {
        try (InputStream is = TemplateHtmlReportBuilder.class.getResourceAsStream(path)) {
            if (is == null) throw new IllegalStateException("模板不存在: " + path);
            try (Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name())) {
                scanner.useDelimiter("\\A");
                return scanner.hasNext() ? scanner.next() : "";
            }
        }
    }

    private static String buildSummaryBlock(Map<String, Object> summary) {
        double totalPnl = getDouble(summary, "totalPnl");
        double winRate = getDouble(summary, "winRate");
        double avgWin = getDouble(summary, "avgWin");
        double avgLoss = getDouble(summary, "avgLoss");
        double rrr = getDouble(summary, "rrr");

        StringBuilder sb = new StringBuilder();
        sb.append("<p>总盈亏：<b>").append(DF2.format(totalPnl)).append("</b></p>");
        sb.append("<p>胜率：<b>").append(DF_PCT.format(winRate)).append("</b></p>");
        sb.append("<p>平均盈利：<b>").append(DF2.format(avgWin)).append("</b></p>");
        sb.append("<p>平均亏损：<b>").append(DF2.format(-avgLoss)).append("</b></p>");
        sb.append("<p>盈亏比（RRR）：<b>").append(DF2.format(rrr)).append("</b></p>");
        return sb.toString();
    }

    private static String buildTimeBlock(Map<String, Double> timeStats) {
        StringBuilder sb = new StringBuilder("<ul>");
        sb.append("<li>上午：").append(DF2.format(timeStats.getOrDefault("am", 0.0))).append("</li>");
        sb.append("<li>下午：").append(DF2.format(timeStats.getOrDefault("pm", 0.0))).append("</li>");
        sb.append("<li>夜盘：").append(DF2.format(timeStats.getOrDefault("night", 0.0))).append("</li>");
        sb.append("</ul>");
        return sb.toString();
    }

    private static String buildStrategyBlock(Map<String, Integer> strategyCount) {
        if (strategyCount.isEmpty()) return "<p>暂无策略标签数据。</p>";
        StringBuilder sb = new StringBuilder("<h3>策略标签</h3><ul>");
        for (Map.Entry<String, Integer> e : strategyCount.entrySet()) {
            sb.append("<li>").append(e.getKey()).append("：<b>")
                    .append(e.getValue()).append("</b> 笔</li>");
        }
        sb.append("</ul>");
        return sb.toString();
    }

    private static String buildEmotionBlock(Map<String, Integer> emotionCount) {
        if (emotionCount.isEmpty()) return "<p>暂无情绪标签数据。</p>";
        StringBuilder sb = new StringBuilder("<h3>情绪标签</h3><ul>");
        for (Map.Entry<String, Integer> e : emotionCount.entrySet()) {
            sb.append("<li>").append(e.getKey()).append("：<b>")
                    .append(e.getValue()).append("</b> 笔</li>");
        }
        sb.append("</ul>");
        return sb.toString();
    }

    private static String buildTableBlock(List<Trade> trades) {
        StringBuilder sb = new StringBuilder();
        sb.append("<table><tr>")
                .append("<th>#</th><th>开仓时间</th><th>平仓时间</th><th>品种</th>")
                .append("<th>方向</th><th>开仓价</th><th>平仓价</th><th>手数</th>")
                .append("<th>盈亏</th><th>盈亏率</th><th>持仓(分)</th>")
                .append("<th>滑点</th><th>EntryEff</th><th>ExitEff</th>")
                .append("<th>策略</th><th>止损分析</th><th>情绪</th>")
                .append("</tr>");

        int i = 1;
        for (Trade t : trades) {
            sb.append("<tr>");
            sb.append("<td>").append(i++).append("</td>");
            sb.append("<td>").append(t.openTime).append("</td>");
            sb.append("<td>").append(t.closeTime).append("</td>");
            sb.append("<td>").append(t.symbol).append("</td>");
            sb.append("<td>").append(t.side).append("</td>");
            sb.append("<td>").append(t.openPrice).append("</td>");
            sb.append("<td>").append(t.closePrice).append("</td>");
            sb.append("<td>").append(t.volume).append("</td>");
            sb.append("<td>").append(DF2.format(t.pnl)).append("</td>");
            sb.append("<td>").append(DF_PCT.format(t.pnlRatio)).append("</td>");
            sb.append("<td>").append(t.holdingMinutes).append("</td>");
            sb.append("<td>").append(DF4.format(t.slippage)).append("</td>");
            sb.append("<td>").append(DF2.format(t.entryEfficiency)).append("</td>");
            sb.append("<td>").append(DF2.format(t.exitEfficiency)).append("</td>");
            sb.append("<td>").append(t.strategyHybridTag).append("</td>");
            sb.append("<td>").append(t.stopAnalysis == null ? "" : t.stopAnalysis).append("</td>");
            sb.append("<td>").append(t.emotionTag == null ? "" : t.emotionTag).append("</td>");
            sb.append("</tr>");
        }
        sb.append("</table>");
        return sb.toString();
    }

    private static double getDouble(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return 0;
        if (v instanceof Number) return ((Number) v).doubleValue();
        try {
            return Double.parseDouble(String.valueOf(v));
        } catch (Exception e) {
            return 0;
        }
    }
}