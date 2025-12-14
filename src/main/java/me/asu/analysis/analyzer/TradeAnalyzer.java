package me.asu.analysis.analyzer;

import me.asu.analysis.model.Trade;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计整个交易账户的总体表现：
 *  - 总盈亏
 *  - 胜率
 *  - 平均盈利 / 平均亏损
 *  - 盈亏比（RRR）
 *  - 最大连亏
 *  - 最大盈利 / 最大亏损
 *  - 亏损最多的品种
 */
public class TradeAnalyzer {

    public static Map<String, Object> analyze(List<Trade> trades) {

        Map<String, Object> r = new HashMap<>();

        double totalPnl = trades.stream().mapToDouble(t -> t.pnl).sum();
        long winCount = trades.stream().filter(t -> t.pnl > 0).count();
        long lossCount = trades.stream().filter(t -> t.pnl < 0).count();
        long total = trades.size();

        double winRate = total > 0 ? (double) winCount / total : 0;

        double avgWin = trades.stream()
                .filter(t -> t.pnl > 0)
                .mapToDouble(t -> t.pnl)
                .average()
                .orElse(0);

        double avgLoss = trades.stream()
                .filter(t -> t.pnl < 0)
                .mapToDouble(t -> -t.pnl)
                .average()
                .orElse(0);

        double rrr = (avgLoss > 0) ? avgWin / avgLoss : 0;

        double maxWin = trades.stream().mapToDouble(t -> t.pnl).max().orElse(0);
        double maxLoss = trades.stream().mapToDouble(t -> t.pnl).min().orElse(0);

        // 最大连续亏损
        int maxConsecLoss = 0, cur = 0;
        for (Trade t : trades) {
            if (t.pnl < 0) {
                cur++;
                maxConsecLoss = Math.max(maxConsecLoss, cur);
            } else {
                cur = 0;
            }
        }

        // 按品种统计总盈亏，找亏损最多的
        Map<String, Double> bySymbol = trades.stream()
                .collect(Collectors.groupingBy(
                        t -> t.symbol,
                        Collectors.summingDouble(t -> t.pnl)
                ));

        String worstSymbol = bySymbol.entrySet()
                .stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("-");

        // 填充结果
        r.put("totalPnl", totalPnl);
        r.put("winRate", winRate);
        r.put("avgWin", avgWin);
        r.put("avgLoss", avgLoss);
        r.put("rrr", rrr);
        r.put("maxWin", maxWin);
        r.put("maxLoss", maxLoss);
        r.put("maxConsecutiveLoss", maxConsecLoss);
        r.put("worstSymbol", worstSymbol);

        return r;
    }
}