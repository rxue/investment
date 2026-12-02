package io.github.rxue.investment.transaction.op;

import io.github.rxue.investment.transaction.Loader;
import io.github.rxue.investment.transaction.SecurityRepository;
import io.github.rxue.investment.transaction.Transaction;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class OPTransactionLoader implements Loader {
    private final Converter converter;
    OPTransactionLoader(Converter converter) {
        this.converter = converter;
    }
    public OPTransactionLoader(SecurityRepository securityRepository) {
        this(new Converter(securityRepository));
    }

    private static final CSVFormat FORMAT = CSVFormat.DEFAULT.builder()
            .setDelimiter(';')
            .setHeader()                 // read column names from the first line
            .setSkipHeaderRecord(true)
            .get();

    private List<OPTransaction> loadOriginal(InputStream inputStream) {
        try(CSVParser csvParser = CSVParser.parse(inputStream, StandardCharsets.ISO_8859_1, FORMAT)) {
            return csvParser.stream()
                    .map(OPTransactionLoader::toCustomTransaction)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static OPTransaction toCustomTransaction(CSVRecord csvRecord) {
        return new OPTransaction(csvRecord.get("Kirjauspäivä"),
                csvRecord.get("Määrä EUROA"),
                csvRecord.get("Laji"),
                csvRecord.get("Selitys"),
                csvRecord.get("Saaja/Maksaja"),
                csvRecord.get("Viesti"));
    }

    @Override
    public List<Transaction> load(InputStream inputStream) {
        return loadOriginal(inputStream).stream()
                .map(converter::convert)
                .toList();
    }
}
