package io.learnkube.knote.storage;

import java.io.InputStream;

public interface ObjectStorage {
    void put(String key, InputStream data, long size, String contentType) throws Exception;
    StoredObject get(String key) throws Exception;
    record StoredObject(InputStream stream, String contentType, long size) implements AutoCloseable {
        @Override public void close() throws Exception { stream.close(); }
    }
}
