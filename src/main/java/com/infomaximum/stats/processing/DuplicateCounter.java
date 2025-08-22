package com.infomaximum.stats.processing;

import java.io.Closeable;
import java.io.IOException;

public interface DuplicateCounter extends Closeable {
    void accept(String group, String type) throws IOException;
    DuplicatesReport snapshot() throws IOException;
    @Override
    void close() throws IOException;
}


