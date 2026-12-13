package io.smallrye.config;

import io.smallrye.config.ProfileConfigSourceInterceptor;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ProfileConfigSourceInterceptor_convertProfile_6_STest {

    @Test
    public void testConvertProfile() {
        // null input should yield an empty list
        List<String> result = ProfileConfigSourceInterceptor.convertProfile(null);
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // empty string should also yield an empty list
        result = ProfileConfigSourceInterceptor.convertProfile("");
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // single profile without commas
        result = ProfileConfigSourceInterceptor.convertProfile("dev");
        assertThat(result, contains("dev"));

        // multiple profiles separated by commas
        result = ProfileConfigSourceInterceptor.convertProfile("dev,prod");
        assertThat(result, contains("dev", "prod"));

        // profiles with surrounding whitespace should be trimmed
        result = ProfileConfigSourceInterceptor.convertProfile("  dev  ,  prod  , test  ");
        assertThat(result, contains("dev", "prod", "test"));

        // duplicate entries are preserved (method does not deduplicate)
        result = ProfileConfigSourceInterceptor.convertProfile("dev,dev,prod");
        assertThat(result, contains("dev", "dev", "prod"));
    }
}
