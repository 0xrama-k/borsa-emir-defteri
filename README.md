# Stock Exchange Order Book System

Java 17 console application for a Data Structures course project. The app simulates a simple stock exchange order book with buy/sell limit orders, automatic matching, cancellation, reports, and performance comparison.

## Run

Compile from the project root:

```bash
javac -d out src/main/java/model/*.java src/main/java/service/*.java src/main/java/util/*.java src/main/java/Main.java
```

Run:

```bash
java -cp out Main
```

## Menu

- `1` Add Buy Order
- `2` Add Sell Order
- `3` Display Order Book
- `4` Search Order by ID
- `5` Cancel Order
- `6` Show Trade History
- `7` Show Best Bid / Best Ask
- `8` Show Price Level Summary
- `9` Run Performance Test
- `10` Load Sample Data
- `11` Show Market Summary
- `12` Show User Trade Graph
- `0` Exit

## Data Structures Used

- `PriorityQueue`: buy and sell order priority by price-time priority.
- `HashMap`: order lookup by order ID.
- `LinkedList`: chronological trade history.
- `Stack`: action history for added and cancelled orders.
- `ArrayList`: snapshots, sample data, and performance test data.
- `Set`: unique users and stock symbols.
- `TreeMap`: aggregated price levels by stock symbol.
- `Map<String, Map<String, Integer>>`: simple user trade graph.

## Matching Rules

Buy orders match sell orders when `buyPrice >= sellPrice`. Sell orders match buy orders under the same condition. If quantities differ, the smaller quantity is traded and the remaining quantity stays active. Trade price uses the resting order price.
