package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#addDiscoveredSources()}.
 */
public class SmallRyeConfigBuilder_addDiscoveredSources_2_STest {

    @Test
    public void testAddDiscoveredSources() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test and verify the fluent API contract
        SmallRyeConfigBuilder returned = builder.addDiscoveredSources();
        assertSame("addDiscoveredSources should return the same builder instance", builder, returned);

        // Build the configuration and verify that at least one config source has been discovered
        SmallRyeConfig config = builder.build();
        assertNotNull("The built SmallRyeConfig must not be null", config);

        // The Hamcrest matcher `empty()` works with `Iterable<?>`. Cast the actual value to
        // `Iterable<?>` to avoid generic type‑inference problems.
        assertThat("Discovered config sources should not be empty",
                (Iterable<?>) config.getConfigSources(),
                Matchers.not(Matchers.empty()));
    }
}
