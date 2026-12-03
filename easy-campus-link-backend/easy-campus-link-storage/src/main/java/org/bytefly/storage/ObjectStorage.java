package org.bytefly.storage;

import java.io.InputStream;

public interface ObjectStorage {

    String upload(String objectName, InputStream inputStream, long size, String contentType);

    String publicUrl(String objectName);
}
