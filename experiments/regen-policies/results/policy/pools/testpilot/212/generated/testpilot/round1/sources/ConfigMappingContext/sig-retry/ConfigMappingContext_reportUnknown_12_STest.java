package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

/**
 * Test for {@link ConfigMappingContext#reportUnknown(java.util.Set)}.
 * The test builds a configuration containing an unknown property and verifies that
 * {@code reportUnknown} (invoked internally during mapping validation) throws a
 * {@link ConfigValidationException} with a problem that mentions the unknown property.
 */
public class ConfigMappingContext_reportUnknown_12_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String known();
    }

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static ConfigSource mapConfigSource(String name, Map<String, String> properties) {
        return new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(properties);
            }

            @Override
            public String getValue(String propertyName) {
                return properties.get(propertyName);
            }

            @Override
            public String getName() {
                return name;
            }

            @Override
            public int getOrdinal() {
                // Use a high ordinal so it overrides any default sources
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                return properties.keySet();
            }
        };
    }

    @Test
    public void testReportUnknown() {
        // Prepare a configuration with one known property (my.known) and one unknown property (unknown.prop)
        Map<String, String> props = new HashMap<>();
        props.put("my.known", "value");
        props.put("unknown.prop", "value");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .addDiscoveredInterceptors()
                .withSources(mapConfigSource("test", props))
                .withMapping(MyConfig.class);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Attempt to obtain the mapping – this triggers validation which calls reportUnknown internally.
        try {
            config.getConfigMapping(MyConfig.class);
            fail("Expected ConfigValidationException due to unknown configuration property");
        } catch (ConfigValidationException e) {
            // Verify that the exception contains a problem referencing the unknown property.
            boolean containsUnknown = e.getProblems().stream()
                    .anyMatch(p -> p.getMessage() != null && p.getMessage().contains("unknown.prop"));
            assertTrue("ConfigValidationException should contain a problem for 'unknown.prop'", containsUnknown);
        }
    }
}
