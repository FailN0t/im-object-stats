package com.infomaximum.stats.io;

import com.infomaximum.stats.model.ObjectRecord;

import java.io.Closeable;
import java.io.IOException;

public interface RecordReader extends Closeable {
    boolean hasNext() throws IOException;
    ObjectRecord next() throws IOException;
    @Override
    void close() throws IOException;
}


