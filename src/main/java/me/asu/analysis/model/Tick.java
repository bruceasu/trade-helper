package me.asu.analysis.model;
import java.time.LocalDateTime;

/**
 * 外汇 Tick 行情
 * 格式：timestamp,bid,ask
 */
public class Tick {

    public LocalDateTime timestamp;
    public double bid;
    public double ask;

    @Override
    public String toString() {
        return "Tick{" +
                "timestamp=" + timestamp +
                ", bid=" + bid +
                ", ask=" + ask +
                '}';
    }
}
