package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceInterceptorContext;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigSources_getValue_1_SUTest {

    /**
     * Verifies that {@link SmallRyeConfigSources#getValue(ConfigSourceInterceptorContext, String)}
     * correctly resolves a property from a custom {@link ConfigSource}. The test builds a
     * {@link SmallRyeConfig} with a single in‑memory source, obtains the interceptor context
     * from the config and asks {@code SmallRyeConfigSources} for the value of a known key.
     * The returned {@link ConfigValue} is then inspected for name, value, source name and
     * source ordinal.
     */
    @Test
    public void testGetValue() {
        // --------------------------------------------------------------------
        // 1. Prepare a simple ConfigSource that contains a single property.
        // --------------------------------------------------------------------
        final String key = "my.prop";
        final String value = "myValue";

        ConfigSource testSource = new ConfigSource() {
            private final Map<String, String> data = Collections.singletonMap(key, value);

            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public Set<String> getPropertyNames() {
                return new HashSet<>(data.keySet());
            }

            @Override
            public String getValue(String propertyName) {
                return data.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // Choose an ordinal that is higher than the default sources to make sure it wins.
                return 300;
            }
        };

        // --------------------------------------------------------------------
        // 2. Build a SmallRyeConfig that uses only the test source.
        // --------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(testSource)   // add our source
                .addDefaultSources()       // (optional) add defaults – they will have lower ordinal
                .build();

        // --------------------------------------------------------------------
        // 3. Obtain the interceptor context from the config.
        // --------------------------------------------------------------------
        ConfigSourceInterceptorContext ctx = config.getConfigSourceInterceptorContext();

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        ConfigValue result = SmallRyeConfigSources.getValue(ctx, key);

        // --------------------------------------------------------------------
        // 5. Verify the result.
        // --------------------------------------------------------------------
        assertNotNull("ConfigValue must not be null for an existing property", result);
        assertThat(result.getName(), is(key));
        assertThat(result.getValue(), is(value));
        assertThat(result.getSourceName(), is("test-source"));
        assertThat(result.getSourceOrdinal(), is(300));

        // --------------------------------------------------------------------
        // 6. Also verify that a missing key yields null.
        // --------------------------------------------------------------------
        ConfigValue missing = SmallRyeConfigSources.getValue(ctx, "does.not.exist");
        assertNull("ConfigValue must be null for a missing property", missing);
    }
}
