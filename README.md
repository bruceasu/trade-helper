# 一、外汇 Tick 数据常用格式（CSV）：
```csv
timestamp,bid,ask
2024-01-01 09:30:01.123,1.23456,1.23460
2024-01-01 09:30:01.245,1.23458,1.23462
```

说明：

| 字段 |	含义 |
|-----|---------|
| timestamp	| 精确到毫秒 |
| bid | 	买价（市场卖给你） |
| ask |	卖价（市场买你的）|


# 二、外汇 1 分钟 K 线数据格式（通用 MT4 / Dukascopy 风格）
```csv
timestamp,open,high,low,close,volume
2024-01-01 09:30:00,1.23456,1.23480,1.23420,1.23470,120
```

说明：

|字段	|说明|
|-----|---------|
|timestamp	|分钟的开始时间（建议使用 UTC+0）|
|open	|开盘价|
|high	|最高价|
|low	|最低价|
|close	|收盘价|
|volume	Tick |数量（外汇没有真实成交量）|

# 三、交易记录格式（统一格式）

我们为你的交易系统定义一个通用格式：
```csv
open_time,close_time,symbol,side,open_price,close_price,volume
2024-01-01 09:31:10,2024-01-01 10:05:32,EURUSD,long,1.23450,1.23520,10000
```

说明：

|字段	| 含义|
|-----|---------|
|open_time	|平仓时间（精确到秒）|
|close_time	|开仓时间|
|symbol	|EURUSD, GBPUSD, USDJPY...|
|side	|long / short|
|open_price	|开仓价|
|close_price	|平仓价|
|volume	|手数 × 10000（标准汇兑数量）|