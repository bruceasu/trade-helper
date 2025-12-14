package me.asu.analysis.analyzer;

import me.asu.analysis.model.Tick;
import me.asu.analysis.model.Trade;
import java.util.List;

/**
 * <dl>
 * <dt>滑点分析</dt>
 * <dd>基于 Tick 行情准确匹配最近成交点</dd>
 * </dl>
 * 
 * <p>
 * 滑点 = 预期成交价 - 实际成交价（基于 Tick）
 * 对于外汇：
 * <ul>
 * <li>做多实际成交价 ≈ ask </li>
 * <li>做空实际成交价 ≈ bid </li>
 * </ul>
 * 基于 Tick 的逐毫秒重建逻辑：
 * <pre>
 * 找到交易开仓时间附近的 Tick 数据：
 *    找到最接近 openTime 的 tick
 *       if side == long → 实际开仓价 = tick.ask
 *       if side == short → 实际开仓价 = tick.bid
 *
 * 滑点 = 实际开仓价 − 交易记录的 open_price
 *
 * </pre>
 */
public class SlippageAnalyzer {

    public static double compute(Trade t, List<Tick> ticks) {

        Tick nearest = ticks.stream()
                .filter(x -> Math.abs(x.timestamp.until(t.openTime, java.time.temporal.ChronoUnit.MILLIS)) < 2000)
                .sorted((a, b) ->
                        Long.compare(
                                Math.abs(a.timestamp.until(t.openTime, java.time.temporal.ChronoUnit.MILLIS)),
                                Math.abs(b.timestamp.until(t.openTime, java.time.temporal.ChronoUnit.MILLIS))
                        ))
                .findFirst().orElse(null);

        if (nearest == null) return 0;

        double actual = ("long".equalsIgnoreCase(t.side)) ? nearest.ask : nearest.bid;

        return actual - t.openPrice;
    }
}