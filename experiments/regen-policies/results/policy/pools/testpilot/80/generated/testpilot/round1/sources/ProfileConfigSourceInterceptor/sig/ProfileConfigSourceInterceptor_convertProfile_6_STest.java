package io.smallrye.config;

import java.util.List;
import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_convertProfile_6_STest {

    @Test
    public void testConvertProfile() {
        // null input should yield an empty list
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertTrue("Result should be empty for null input", result.isEmpty());

        // empty string should also yield an empty list
        result = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue("Result should be empty for empty string", result.isEmpty());

        // single profile – list contains exactly that profile
        result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals("Single profile conversion failed",
                Collections.singletonList("dev"), result);

        // multiple profiles separated by commas with surrounding whitespace
        result = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        assertEquals("Multiple profile conversion with whitespace failed",
                Arrays.asList("dev", "prod", "test"), result);

        // input containing empty entries – they should be ignored
        result = ProfileConfigSourceInterceptor.convertProfile("dev,,prod,  ,test");
        assertEquals("Empty entries should be ignored",
                Arrays.asList("dev", "prod", "test"), result);
    }
}
