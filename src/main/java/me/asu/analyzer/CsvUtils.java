package me.asu.anlyzer;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class CsvUtils {

    public static List<Trade> readTrades(String file) throws Exception {
        List<Trade> trades = new ArrayList<>();
        BufferedReader br = new BufferedReader(new FileReader(file));

        String header = br.readLine(); // 跳过表头
        String line;

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        while ((line = br.readLine()) != null) {
            String[] arr = line.split(",");

            Trade t = new Trade();
            t.dateOpen = LocalDateTime.parse(arr[0], fmt);
            t.dateClose = LocalDateTime.parse(arr[1], fmt);
            t.symbol = arr[2];
            t.side = arr[3];
            t.priceOpen = Double.parseDouble(arr[4]);
            t.priceClose = Double.parseDouble(arr[5]);
            t.volume = Double.parseDouble(arr[6]);

            t.calculate();

            trades.add(t);
        }

        return trades;
    }
}
