package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 */
public class ConfigMappingLoader_getConfigMapping_2_SBTest {

    // A simple config‑mapping interface used for the positive test case.
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();
    }

    @Test
    public void testGetConfigMapping() {
        // ----- Positive scenario -------------------------------------------------
        // The loader should return a non‑null {@link ConfigMapping} that can create a
        // proxy implementing the supplied config‑mapping interface.
        ConfigMapping configMapping = ConfigMappingLoader.getConfigMapping(MyConfig.class);
        assertNotNull("ConfigMapping should not be null", configMapping);

        // Obtain the actual mapping proxy.
        MyConfig mapping = configMapping.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping proxy should not be null", mapping);
        assertTrue("Returned object should implement MyConfig", mapping instanceof MyConfig);

        // Because no configuration source is provided, the default value for the
        // property is expected to be null.
        assertNull("Property 'name' should be null when no config source is present",
                mapping.name());

        // ----- Negative scenario -------------------------------------------------
        // Supplying a class that is not a config‑mapping interface must result in an
        // IllegalArgumentException with a message that mentions the invalid class.
        try {
            ConfigMappingLoader.getConfigMapping(String.class);
            fail("Expected IllegalArgumentException for non‑config‑mapping class");
        } catch (IllegalArgumentException e) {
            // The exact wording of the message is defined in ConfigMessages; we only
            // assert that it contains a hint about the invalid mapping class.
            assertThat(e.getMessage(),
                    Matchers.containsString("Invalid config mapping"));
        }
    }
}
