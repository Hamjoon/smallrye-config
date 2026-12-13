package io.smallrye.config;

import io.smallrye.config.PropertiesConfigSourceProvider;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getFileExtensions_2_SBTest {

    @Test
    public void testGetFileExtensions() {
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider();
        String[] extensions = provider.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions);
    }
}
