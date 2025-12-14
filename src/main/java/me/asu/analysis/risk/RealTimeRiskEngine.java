package me.asu.analysis.risk;
import me.asu.analysis.model.Position;

/**
 * 实时风险评估引擎
 *
 * 根据当前持仓和最新的市场数据，评估风险等级并给出操作建议
 */
public class RealTimeRiskEngine {

    public enum AlertLevel { NONE, INFO, WARNING, CRITICAL }

    public static class Alert {
        public AlertLevel level;
        public String msg;

        public Alert(AlertLevel level, String msg) {
            this.level = level;
            this.msg = msg;
        }
    }

    public static Alert evaluate(Position pos, double atr, double macd, String structure) {

        double drawdown = pos.pnlNow - pos.pnlPeak; // <= 0
        double ddInAtr = atr > 0 ? drawdown / atr : 0;

        // LEVEL 1：轻度回撤
        if (ddInAtr <= -0.3 && ddInAtr > -0.5) {
            return new Alert(AlertLevel.INFO,
                    "轻度回撤 " + String.format("%.2f", ddInAtr) + " ATR，可注意");
        }

        // LEVEL 2：明显回撤 + 动能减弱
        if (ddInAtr <= -0.5 && ddInAtr > -1.0) {
            return new Alert(AlertLevel.WARNING,
                    "回撤超过 0.5 ATR，MACD=" + macd + "，建议收紧止损/部分止盈");
        }

        // LEVEL 3：严重风险
        if (ddInAtr <= -1.0 || pos.pnlNow < 0) {
            boolean reverse = structure.contains("LH") || structure.contains("LL");
            String extra = reverse ? " | 结构反转" : "";
            return new Alert(AlertLevel.CRITICAL,
                    "严重回撤 ≥ 1 ATR 或转亏" + extra + " → 建议立即止损/减仓");
        }

        return new Alert(AlertLevel.NONE, "正常");
    }
}