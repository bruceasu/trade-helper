package me.asu.analysis.loader;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import me.asu.analysis.model.Tick;

/**
 * 加载外汇 Tick 行情
 * 格式：
 * timestamp,bid,ask
 * 例：
 * 2024-01-01 09:30:01.123,1.23456,1.23460
 */
public class TickLoader {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static List<Tick> load(String file) throws Exception {

        List<Tick> ticks = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));

        String header = br.readLine(); // 跳过表头
        String line;

        while ((line = br.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] a = line.split(",");

            Tick t = new Tick();
            t.timestamp = LocalDateTime.parse(a[0], FMT);
            t.bid = Double.parseDouble(a[1]);
            t.ask = Double.parseDouble(a[2]);

            ticks.add(t);
        }

        br.close();
        return ticks;
    }
}
