package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import java.util.Collections;
import org.junit.Test;
import static org.junit.Assert.*;

public class ProfileConfigSourceInterceptor_convertProfile_6_SBTest {

    @Test
    public void testConvertProfile() {
        // null input should yield an empty list
        List<String> resultNull = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull("Result should never be null", resultNull);
        assertTrue("Result should be empty for null input", resultNull.isEmpty());

        // empty string should also yield an empty list
        List<String> resultEmpty = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(resultEmpty);
        assertTrue("Result should be empty for empty string", resultEmpty.isEmpty());

        // single profile without commas
        List<String> resultSingle = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertEquals(Collections.singletonList("dev"), resultSingle);

        // multiple profiles with spaces and commas
        List<String> resultMultiple = ProfileConfigSourceInterceptor.convertProfile("dev, test ,prod");
        assertEquals(3, resultMultiple.size());
        assertEquals("dev", resultMultiple.get(0));
        assertEquals("test", resultMultiple.get(1));
        assertEquals("prod", resultMultiple.get(2));

        // profiles with leading/trailing whitespace only
        List<String> resultWhitespace = ProfileConfigSourceInterceptor.convertProfile("  dev  ,  prod  ");
        assertEquals(2, resultWhitespace.size());
        assertEquals("dev", resultWhitespace.get(0));
        assertEquals("prod", resultWhitespace.get(1));
    }
}
