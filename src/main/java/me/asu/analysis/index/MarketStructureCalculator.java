package me.asu.analysis.index;

import me.asu.analysis.model.Candle;
import java.util.List;

/**
 * 市场结构（HH/HL）
 *
 * 识别：<ul>
 * <li>HH → Higher High</li>
 * <li>HL → Higher Low</li>
 * <li>LH → Lower High</li>
 * <li>LL → Lower Low</li>
 * </ul> 
 * 
 * 基本规则：
 * 
 * <pre><code>
 * if high[i] > high[i-1] ⇒ HH
 * if low[i]  > low[i-1]  ⇒ HL
 * if high[i] < high[i-1] ⇒ LH
 * if low[i]  < low[i-1]  ⇒ LL
 * </code></pre>
 * 
 * 结论：
 * 
 * 用于判断：<ul>
 * <li>上升趋势（HH-HL）</li>
 * <li>下跌趋势（LH-LL）</li>
 * <li>震荡（混合结构）</li>
 * </ul>
 */
public class MarketStructureCalculator {

    public static void compute(List<Candle> candles) {
        if (candles.size() < 2) return;
        
        StringBuilder sb = new StringBuilder();

        for (int i = 1; i < candles.size(); i++) {
            Candle prev = candles.get(i - 1);
            Candle curr = candles.get(i);

            sb.setLength(0);
            if (curr.high > prev.high) sb.append("HH;");
            if (curr.low > prev.low) sb.append("HL;");
            if (curr.high < prev.high) sb.append("LH;");
            if (curr.low < prev.low) sb.append("LL;");

            curr.structureTag = sb.toString();
        }
    }
}
