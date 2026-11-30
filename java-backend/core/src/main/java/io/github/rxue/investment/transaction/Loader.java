package io.github.rxue.investment.transaction;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;

@FunctionalInterface
public interface Loader {
    List<Transaction> load(InputStream inputStreamStream);
}
