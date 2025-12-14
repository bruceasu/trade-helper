package me.asu.analysis.analyzer;

import me.asu.analysis.model.Trade;

import java.time.LocalTime;
import java.util.*;

/**
 * 上午/下午/夜盘分析
 */ 
public class TimePeriodAnalyzer {

    public static Map<String, Double> analyze(List<Trade> trades) {
        Map<String, Double> result = new HashMap<>();

        double morning = 0, afternoon = 0, night = 0;

        for (Trade t : trades) {
            LocalTime time = t.openTime.toLocalTime();

            if (time.isBefore(LocalTime.of(11, 30))) {
                morning += t.pnl;
            } else if (time.isBefore(LocalTime.of(16, 0))) {
                afternoon += t.pnl;
            } else {
                night += t.pnl;
            }
        }

        result.put("am", morning);
        result.put("pm", afternoon);
        result.put("night", night);

        return result;
    }
}