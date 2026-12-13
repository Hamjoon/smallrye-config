package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertiesConfigSourceProvider_getFileExtensions_2_SBTest {

    @Test
    public void testGetFileExtensions() {
        // The constructor now requires a location, a class loader and a flag indicating
        // whether the provider is optional. Supplying an empty location, the current
        // context class loader and 'false' (not optional) satisfies the signature.
        PropertiesConfigSourceProvider provider = new PropertiesConfigSourceProvider(
                "", Thread.currentThread().getContextClassLoader(), false);
        String[] extensions = provider.getFileExtensions();
        assertArrayEquals(new String[] { "properties" }, extensions);
    }
}
