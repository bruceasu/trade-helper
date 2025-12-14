package me.asu.analysis.loader;
import me.asu.analysis.model.Trade;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


/**
 * 加载交易记录 CSV
 * 格式：
 * open_time,close_time,symbol,side,open_price,close_price,volume
 */
public class TradeLoader {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static List<Trade> load(String file) throws Exception {

        List<Trade> list = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));

        String header = br.readLine(); // 跳过表头
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] a = line.split(",");

            Trade t = new Trade();
            t.openTime = LocalDateTime.parse(a[0], FMT);
            t.closeTime = LocalDateTime.parse(a[1], FMT);
            t.symbol = a[2];
            t.side = a[3];
            t.openPrice = Double.parseDouble(a[4]);
            t.closePrice = Double.parseDouble(a[5]);
            t.volume = Double.parseDouble(a[6]);

            // 计算基础指标：盈亏、持仓
            t.computeBasic();

            list.add(t);
        }

        br.close();
        return list;
    }
}
