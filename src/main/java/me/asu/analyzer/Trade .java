package me.asu.anlyzer;

import java.time.LocalDateTime;
import java.time.Duration;

public class Trade {
    public LocalDateTime dateOpen;
    public LocalDateTime dateClose;
    public String symbol;
    public String side;
    public double priceOpen;
    public double priceClose;
    public double volume;

    public double pnl;
    public double pnlRatio;
    public long holdingMinutes;
    public String result;

    public void calculate() {
        // 盈亏金额
        if ("long".equalsIgnoreCase(side)) {
            pnl = (priceClose - priceOpen) * volume;
        } else {
            pnl = (priceOpen - priceClose) * volume;
        }

        // 盈亏率
        pnlRatio = pnl / (priceOpen * volume);

        // 持仓时间（分钟）
        holdingMinutes = Duration.between(dateOpen, dateClose).toMinutes();

        // 盈亏分类
        if (pnl > 0) result = "win";
        else if (pnl < 0) result = "loss";
        else result = "even";
    }
}
