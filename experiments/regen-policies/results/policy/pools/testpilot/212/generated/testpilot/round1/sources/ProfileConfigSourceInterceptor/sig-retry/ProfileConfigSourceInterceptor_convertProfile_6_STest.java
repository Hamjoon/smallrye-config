package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ProfileConfigSourceInterceptor_convertProfile_6_STest {

    @Test
    public void testConvertProfile() {
        // Normal comma‑separated profile string with whitespace
        List<String> result = ProfileConfigSourceInterceptor.convertProfile("dev, prod ,test");
        assertEquals(3, result.size());
        assertThat(result, Matchers.contains("dev", "prod", "test"));

        // Empty string should yield an empty list
        List<String> emptyResult = ProfileConfigSourceInterceptor.convertProfile("");
        assertTrue(emptyResult.isEmpty());

        // Null input should throw a NullPointerException (method does not accept null)
        try {
            ProfileConfigSourceInterceptor.convertProfile(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected exception
        }

        // Trailing/leading commas and extra whitespace are ignored
        List<String> trickyResult = ProfileConfigSourceInterceptor.convertProfile("  ,  dev , , prod,, ");
        assertEquals(2, trickyResult.size());
        assertThat(trickyResult, Matchers.contains("dev", "prod"));
    }
}
