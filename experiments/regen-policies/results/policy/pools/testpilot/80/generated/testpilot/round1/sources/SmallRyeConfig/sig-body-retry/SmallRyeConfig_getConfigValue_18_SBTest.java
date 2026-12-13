package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link SmallRyeConfig#getConfigValue(String)}.
 */
public class SmallRyeConfig_getConfigValue_18_SBTest {

    /**
     * Simple {@link ConfigSourceInterceptor} implementation that returns a {@link ConfigValue}
     * for the key {@code "my.key"} and {@code null} for any other key.
     */
    private static class TestInterceptor implements ConfigSourceInterceptor {
        @Override
        public ConfigValue proceed(String name, org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext context) {
            if ("my.key".equals(name)) {
                return ConfigValue.builder()
                        .withName("my.key")
                        .withValue("myValue")
                        .build();
            }
            return null;
        }
    }

    @Test
    public void testGetConfigValue() {
        // -----------------------------------------------------------------
        // Arrange – create a test interceptor that returns a ConfigValue for
        // a known key and null for everything else.
        // -----------------------------------------------------------------
        ConfigSourceInterceptor testInterceptor = new TestInterceptor();

        // -----------------------------------------------------------------
        // Build a SmallRyeConfig that uses the test interceptor.
        // -----------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addInterceptor(testInterceptor)   // use the test interceptor
                .build();

        // -----------------------------------------------------------------
        // Act & Assert – key that exists in the interceptor chain.
        // -----------------------------------------------------------------
        ConfigValue found = config.getConfigValue("my.key");
        assertNotNull("ConfigValue should not be null for an existing key", found);
        assertThat(found.getName(), is("my.key"));
        assertThat(found.getValue(), is("myValue"));

        // -----------------------------------------------------------------
        // Act & Assert – key that does NOT exist in the interceptor chain.
        // The method must return a ConfigValue with the requested name and a null value.
        // -----------------------------------------------------------------
        ConfigValue missing = config.getConfigValue("missing.key");
        assertNotNull("ConfigValue should never be null even when the key is missing", missing);
        assertThat(missing.getName(), is("missing.key"));
        assertNull("Value should be null for a missing key", missing.getValue());
    }
}
