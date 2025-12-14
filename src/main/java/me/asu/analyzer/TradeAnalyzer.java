package me.asu.anlyzer;

import java.util.*;
import java.util.stream.Collectors;

public class TradeAnalyzer {

    public static Map<String, Object> analyze(List<Trade> trades) {
        Map<String, Object> result = new HashMap<>();

        double totalPnl = trades.stream().mapToDouble(t -> t.pnl).sum();
        long winCount = trades.stream().filter(t -> t.pnl > 0).count();
        long lossCount = trades.stream().filter(t -> t.pnl < 0).count();
        long total = trades.size();

        double winRate = total == 0 ? 0 : (double) winCount / total;

        double avgWin = trades.stream().filter(t -> t.pnl > 0).mapToDouble(t -> t.pnl).average().orElse(0);
        double avgLoss = trades.stream().filter(t -> t.pnl < 0).mapToDouble(t -> Math.abs(t.pnl)).average().orElse(0);

        double rr = avgLoss == 0 ? 0 : avgWin / avgLoss;

        // 最大盈利 / 最大亏损
        double maxWin = trades.stream().mapToDouble(t -> t.pnl).max().orElse(0);
        double maxLoss = trades.stream().mapToDouble(t -> t.pnl).min().orElse(0);

        // 连续亏损统计
        int maxConsecutiveLoss = 0, currentLossStreak = 0;
        for (Trade t : trades) {
            if (t.pnl < 0) {
                currentLossStreak++;
                maxConsecutiveLoss = Math.max(maxConsecutiveLoss, currentLossStreak);
            } else {
                currentLossStreak = 0;
            }
        }

        // 黑洞品种（亏损最多的品种）
        Map<String, Double> symbolLoss = trades.stream()
                .collect(Collectors.groupingBy(t -> t.symbol, Collectors.summingDouble(t -> t.pnl)));

        String worstSymbol = symbolLoss.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElse("None");

        result.put("totalPnl", totalPnl);
        result.put("winRate", winRate);
        result.put("avgWin", avgWin);
        result.put("avgLoss", avgLoss);
        result.put("rrr", rr);
        result.put("maxWin", maxWin);
        result.put("maxLoss", maxLoss);
        result.put("maxConsecutiveLoss", maxConsecutiveLoss);
        result.put("worstSymbol", worstSymbol);

        return result;
    }
}
