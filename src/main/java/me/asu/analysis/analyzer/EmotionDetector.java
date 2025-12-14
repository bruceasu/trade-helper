package me.asu.analysis.analyzer;

import me.asu.analysis.model.Trade;

import java.util.List;

/**
 * 情绪交易识别
 * 每笔交易可拥有多个标签
 *  
 * 情绪标签包括：<ul>
 * <li>FOMO（追涨）</li>
 * <li>恐惧止盈（过早平仓）</li>
 * <li>报复交易（亏损后立即加大仓位）</li>
 * <li>扛单（长时间不止损）</li>
 * </ul>
 */
public class EmotionDetector {

    public static String detect(Trade t, List<Trade> history) {
        StringBuilder tag = new StringBuilder();

        // 扛单
        if (t.holdingMinutes > 120 && t.pnl < 0) {
            tag.append("扛单;");
        }

        // 恐惧止盈
        if (t.pnl > 0 && t.holdingMinutes < 3) {
            tag.append("恐惧过早止盈;");
        }

        // FOMO：追涨
        if ("long".equalsIgnoreCase(t.side) && t.entryEfficiency > 0.7) {
            tag.append("FOMO追涨;");
        }
        if ("short".equalsIgnoreCase(t.side) && t.entryEfficiency < 0.3) {
            tag.append("FOMO追跌;");
        }
        // 报复交易
        if (!history.isEmpty()) {
            Trade last = history.get(history.size() - 1);
            if (last.pnl < 0 && t.volume > last.volume * 1.5) {
                tag.append("报复性加仓;");
            }
        }

        return tag.toString();
    }
}