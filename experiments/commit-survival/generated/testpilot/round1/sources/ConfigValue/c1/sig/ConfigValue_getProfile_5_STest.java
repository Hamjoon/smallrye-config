package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getProfile_5_STest {

    @Test
    public void testGetProfile() {
        // ConfigValue with an explicit profile
        ConfigValue withProfile = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        assertEquals("dev", withProfile.getProfile());

        // ConfigValue without a profile (should return null)
        ConfigValue withoutProfile = ConfigValue.builder()
                .withName("my.other.prop")
                .withValue("456")
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutProfile.getProfile());
    }
}
