package io.github.rxue.investment.transaction;

import io.github.rxue.investment.vo.Security;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class SecurityRepository {
    private final static Map<String,Security> CACHE = loadSecurities();
    private static Map<String,Security> loadSecurities() {
        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setDelimiter(',')
                .setHeader()                 // read column names from the first line
                .setSkipHeaderRecord(true)
                .get();
        String csvPath = "/securities.csv";
        URL url = SecurityRepository.class.getResource(csvPath);
        if (url == null) {
            throw new IllegalStateException("Resource not found on classpath: " + url);
        }
        try (CSVParser parser = CSVParser.parse(url, StandardCharsets.UTF_8, format)) {
            Map<String,Security> tickers = new HashMap<>();
            for (CSVRecord record: parser) {
                Security security = new Security(record.get("yahoo_qualified_ticker"));
                tickers.put(record.get("op_ticker"), security);
                tickers.put(record.get("isin"), security);
            }
            return Collections.unmodifiableMap(tickers);
        } catch (IOException ex) {
            throw new UncheckedIOException("Cannot read " + url, ex);
        }
    }

    public Security findByISIN(String isin) {
        return CACHE.get(isin);
    }
    public Security findByOPTicker(String opTicker) {
        return CACHE.get(opTicker);
    }
}
