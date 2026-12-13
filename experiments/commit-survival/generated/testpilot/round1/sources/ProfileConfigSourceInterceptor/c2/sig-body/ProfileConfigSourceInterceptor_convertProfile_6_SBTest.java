package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ProfileConfigSourceInterceptor_convertProfile_6_SBTest {

    @Test
    public void testConvertProfile() {
        // null input should yield an empty list
        List<String> nullResult = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(nullResult);
        assertTrue(nullResult.isEmpty());

        // empty string should also yield an empty list
        List<String> emptyResult = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(emptyResult);
        assertTrue(emptyResult.isEmpty());

        // a single profile without commas
        List<String> single = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(1, single.size());
        assertEquals("dev", single.get(0));

        // multiple profiles separated by commas with surrounding whitespace
        List<String> multiple = ProfileConfigSourceInterceptor.convertProfile("dev, test , prod");
        assertEquals(3, multiple.size());
        // verify order and trimming
        assertThat(multiple, Matchers.contains("dev", "test", "prod"));

        // profiles with extra commas and empty entries should be ignored (resulting in empty strings trimmed away)
        List<String> withEmpty = ProfileConfigSourceInterceptor.convertProfile("dev,, ,test");
        assertEquals(2, withEmpty.size());
        assertThat(withEmpty, Matchers.contains("dev", "test"));
    }
}
