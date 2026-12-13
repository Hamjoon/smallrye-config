package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.property")
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        assertEquals("my.property", configValue.getName());
    }
}
