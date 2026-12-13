package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.source.MapPropertySource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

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
                .withSources(new MapPropertySource("test", props))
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
