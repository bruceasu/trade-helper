package me.asu.analysis.model;

import java.time.LocalDateTime;

public class Position {
    public String symbol;
    public String side;      // "long" / "short"
    public double openPrice;
    public double volume;
    public double pnlNow;
    public double pnlPeak;
    public double atrAtEntry;
    public LocalDateTime openTime;

    // 当前实际生效的止损价（你可以自己设 / 实盘设置）
    public Double stopLossPrice;

    // 系统计算出的“建议移动止损价”
    public Double recommendedStopLoss;
    
    public Position(String symbol, String side, double openPrice, double volume) {
        this.symbol = symbol;
        this.side = side;
        this.openPrice = openPrice;
        this.volume = volume;
        this.pnlPeak = 0;
    }

    public void updatePnl(double bid, double ask) {
        if ("long".equalsIgnoreCase(side)) {
            pnlNow = (bid - openPrice) * volume;
        } else {
            pnlNow = (openPrice - ask) * volume;
        }
        pnlPeak = Math.max(pnlPeak, pnlNow);
    }
    
    @Override
    public String toString() {
        return "me.asu.analysis.model.Position{" +
                "symbol='" + symbol + '\'' +
                ", side='" + side + '\'' +
                ", openPrice=" + openPrice +
                ", volume=" + volume +
                ", pnlNow=" + pnlNow +
                ", pnlPeak=" + pnlPeak +
                '}';
    }
}