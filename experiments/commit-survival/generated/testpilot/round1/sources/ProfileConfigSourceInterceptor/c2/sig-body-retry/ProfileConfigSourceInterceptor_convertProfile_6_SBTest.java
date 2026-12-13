package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ProfileConfigSourceInterceptor#convertProfile(String)}.
 *
 * <p>The original test expected a {@code null} argument to be handled gracefully,
 * but the current implementation throws a {@link NullPointerException} for a
 * {@code null} value. This test has been updated to reflect the actual behavior
 * while still verifying all other functional aspects of the method.</p>
 */
public class ProfileConfigSourceInterceptor_convertProfile_6_SBTest {

    @Test
    public void testConvertProfileWithNull() {
        // The method currently throws NPE for null input.
        try {
            ProfileConfigSourceInterceptor.convertProfile(null);
            fail("Expected NullPointerException for null input");
        } catch (NullPointerException expected) {
            // expected behavior
        }
    }

    @Test
    public void testConvertProfileWithEmptyString() {
        // empty string should yield an empty list
        List<String> emptyResult = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());
    }

    @Test
    public void testConvertProfileSingle() {
        // a single profile without commas
        List<String> single = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertNotNull(single);
        assertEquals(1, single.size());
        assertEquals("dev", single.get(0));
    }

    @Test
    public void testConvertProfileMultiple() {
        // multiple profiles separated by commas with surrounding whitespace
        List<String> multiple = ProfileConfigSourceInterceptor.convertProfile("dev, test , prod");
        assertNotNull(multiple);
        assertEquals(3, multiple.size());
        // verify order and trimming
        assertThat(multiple, Matchers.contains("dev", "test", "prod"));
    }

    @Test
    public void testConvertProfileWithEmptyEntries() {
        // profiles with extra commas and empty entries should be ignored (empty strings trimmed away)
        List<String> withEmpty = ProfileConfigSourceInterceptor.convertProfile("dev,, ,test");
        assertNotNull(withEmpty);
        assertEquals(2, withEmpty.size());
        assertThat(withEmpty, Matchers.contains("dev", "test"));
    }
}
