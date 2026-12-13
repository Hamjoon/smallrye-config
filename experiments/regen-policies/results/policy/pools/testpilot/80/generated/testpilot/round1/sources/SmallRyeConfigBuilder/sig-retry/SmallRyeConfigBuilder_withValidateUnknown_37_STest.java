package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigException;               // <-- fixed import
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#withValidateUnknown(boolean)}.
 */
public class SmallRyeConfigBuilder_withValidateUnknown_37_STest {

    @Test
    public void testWithValidateUnknown() {
        // A ConfigSource that provides a single property which is not mapped to any config key.
        ConfigSource unknownSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap("unknown.prop", "value");
            }

            @Override
            public String getValue(String key) {
                return "unknown.prop".equals(key) ? "value" : null;
            }

            @Override
            public String getName() {
                return "test-unknown-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        // -----------------------------------------------------------------
        // 1. Validation enabled – building the config must fail with a
        //    ConfigException that mentions the unknown property.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderValidate = new SmallRyeConfigBuilder()
                .withSources(unknownSource)
                .withValidateUnknown(true);

        try {
            builderValidate.build();
            fail("Expected ConfigException because unknown property validation is enabled");
        } catch (ConfigException e) {
            // The exception message should contain the name of the unknown property.
            assertThat(e.getMessage(), containsString("unknown.prop"));
        }

        // -----------------------------------------------------------------
        // 2. Validation disabled – building the config must succeed and the
        //    resulting SmallRyeConfig instance should be non‑null.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderNoValidate = new SmallRyeConfigBuilder()
                .withSources(unknownSource)
                .withValidateUnknown(false);

        SmallRyeConfig config = builderNoValidate.build();
        assertNotNull("Config should be built successfully when validation is disabled", config);
    }
}
