package service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class StockFileManager {

    // One lock for each stock
    private final ConcurrentHashMap<String, ReentrantReadWriteLock> locks =
            new ConcurrentHashMap<>();

    // Get lock for a particular stock
    private ReentrantReadWriteLock getLock(String stockName) {

        return locks.computeIfAbsent(
                stockName.toUpperCase(),
                key -> new ReentrantReadWriteLock()
        );
    }


    public void writeStockPrice(
            String stockName,
            Path filePath,
            String data
    ) throws IOException {

        ReentrantReadWriteLock lock = getLock(stockName);

        lock.writeLock().lock();

        try {

            Files.writeString(
                    filePath,
                    data + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

        } finally {

            lock.writeLock().unlock();

        }
    }
    public String readLatestStockPrice(
            String stockName,
            Path filePath
    ) throws IOException {

        ReentrantReadWriteLock lock = getLock(stockName);

        lock.readLock().lock();

        try {

            if (!Files.exists(filePath)) {
                return "No stock data available";
            }

            List<String> lines = Files.readAllLines(
                    filePath,
                    StandardCharsets.UTF_8
            );

            if (lines.isEmpty()) {
                return "No stock data available";
            }

            return lines.getLast();

        } finally {

            lock.readLock().unlock();

        }
    }
}