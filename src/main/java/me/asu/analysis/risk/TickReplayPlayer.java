package me.asu.analysis.risk;

import me.asu.analysis.model.Tick;

import java.io.BufferedReader;
import java.io.FileReader;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class TickReplayPlayer {

    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    public static void replay(String file, Consumer<Tick> tickHandler, long speedMs)
            throws Exception {

        BufferedReader br = new BufferedReader(new FileReader(file));
        br.readLine(); // skip header

        String line;
        while ((line = br.readLine()) != null) {

            String[] a = line.split(",");

            Tick t = new Tick();
            t.timestamp = LocalDateTime.parse(a[0], FMT);
            t.bid = Double.parseDouble(a[1]);
            t.ask = Double.parseDouble(a[2]);

            tickHandler.accept(t);

            Thread.sleep(speedMs); // 模拟真实速度
        }
        br.close();
    }
}