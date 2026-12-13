package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_convertProfile_6_STest {

    @Test
    public void testConvertProfileNormal() {
        // Normal comma‑separated profile string – expect trimmed individual entries
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        assertEquals("Expected three profile entries", 3, result.size());
        assertEquals("dev", result.get(0));
        assertEquals("prod", result.get(1));
        assertEquals("test", result.get(2));
    }

    @Test
    public void testConvertProfileNull() {
        // Null input – the current implementation throws NullPointerException,
        // so we assert that this exception is indeed thrown.
        assertThrows(NullPointerException.class,
                () -> ProfileConfigSourceInterceptor.convertProfile(null));
    }

    @Test
    public void testConvertProfileEmpty() {
        // Empty string – should yield an empty list
        List<String> emptyResult = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue("Empty profile should result in an empty list", emptyResult.isEmpty());
    }

    @Test
    public void testConvertProfileWhitespace() {
        // String with only whitespace – should be treated as empty
        List<String> whitespaceResult = ProfileConfigSourceInterceptor.convertProfile("   ");
        assertTrue("Whitespace‑only profile should result in an empty list", whitespaceResult.isEmpty());
    }
}
