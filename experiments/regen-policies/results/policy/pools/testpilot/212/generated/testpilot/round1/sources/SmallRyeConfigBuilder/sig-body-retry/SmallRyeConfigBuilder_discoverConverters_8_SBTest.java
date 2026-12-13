package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.List;

/**
 * Tests the {@code discoverConverters()} method of {@link SmallRyeConfigBuilder}.
 * The method uses {@link java.util.ServiceLoader} to locate {@link Converter}
 * implementations on the classpath. SmallRye provides a number of built‑in
 * converters (e.g. Boolean, Integer, etc.), so the test verifies that the
 * discovery mechanism returns a non‑empty list and that at least one known
 * converter (the Boolean converter) is present.
 */
public class SmallRyeConfigBuilder_discoverConverters_8_SBTest {

    @Test
    public void testDiscoverConverters() {
        // Create a builder – it lives in the same package, so we can call the
        // package‑private discoverConverters() method directly.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test.
        List<Converter<?>> converters = builder.discoverConverters();

        // Basic sanity checks.
        assertNotNull("discoverConverters() must not return null", converters);
        assertThat("At least one converter should be discovered", converters,
                Matchers.not(Matchers.empty()));

        // Verify that a known built‑in converter (Boolean) is among the results.
        boolean hasBoolean = converters.stream()
                .anyMatch(c -> c.getClass().getSimpleName().toLowerCase().contains("boolean"));
        assertTrue("The discovered converters should include a Boolean converter", hasBoolean);
    }
}
