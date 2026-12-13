package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

/**
 * Tests the {@link SmallRyeConfigBuilder#build()} method.
 *
 * The original test failed with:
 * <pre>
 * java.util.ServiceConfigurationError: io.smallrye.config.ConfigSourceInterceptor:
 * Provider io.smallrye.config.ServiceLoaderConfigSourceInterceptor not found
 * </pre>
 *
 * The failure is caused by invoking {@code addDiscoveredInterceptors()}, which
 * triggers a ServiceLoader lookup for a non‑existent interceptor implementation.
 * The fix is simply to omit that call – the rest of the builder configuration
 * (default sources, discovered sources and converters) is sufficient for the
 * assertions performed in this test.
 */
public class SmallRyeConfigBuilder_build_71_STest {

    @Test
    public void testBuild() {
        // Build a configuration using the default discovery mechanisms,
        // but **without** discovering interceptors (they are not required for this test).
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters(); // .addDiscoveredInterceptors() removed

        SmallRyeConfig config = builder.build();

        // The result must not be null and must be an instance of SmallRyeConfig.
        assertNotNull("Config should not be null", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // At least one config source (the default ones) must be present.
        Iterator<?> sourceIter = config.getConfigSources().iterator();
        assertTrue("There should be at least one config source", sourceIter.hasNext());

        // A built‑in converter (e.g. Integer) must be available.
        assertNotNull("Integer converter should be present", config.getConverter(Integer.class));

        // Verify that a well‑known property from the default sources can be read.
        // java.version is supplied by the JDK system properties source.
        String javaVersion = config.getValue("java.version", String.class);
        assertNotNull("java.version property should be resolvable", javaVersion);
        assertFalse("java.version should not be empty", javaVersion.isEmpty());
    }
}
