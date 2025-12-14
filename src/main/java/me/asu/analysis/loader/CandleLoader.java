package me.asu.analysis.loader;

import me.asu.analysis.model.Candle;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CandleLoader {
    static DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static List<Candle> load(String file) throws Exception {
        List<Candle> candles = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));

        br.readLine();
        String line;

       
        while ((line = br.readLine()) != null) {
            String[] a = line.split(",");

            Candle c = new Candle();
            c.timestamp = LocalDateTime.parse(a[0], fmt);
            c.open = Double.parseDouble(a[1]);
            c.high = Double.parseDouble(a[2]);
            c.low = Double.parseDouble(a[3]);
            c.close = Double.parseDouble(a[4]);
            c.volume = Long.parseLong(a[5]);

            candles.add(c);
        }

        return candles;
    }
}
