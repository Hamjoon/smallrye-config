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
public class ConfigMappingLoader_getConfigMapping_2_SBUTest {

    // A valid config‑mapping interface – the loader should create a proxy for it.
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        // a simple accessor; the actual value is not important for this test
        String name();
    }

    // An interface that is *not* a config‑mapping – the loader must reject it.
    public interface NotMapping {
        String something();
    }

    @Test
    public void testGetConfigMapping() {
        // --------------------------------------------------------------------
        // 1. Positive case – a proper @ConfigMapping interface
        // --------------------------------------------------------------------
        // The loader now returns a generic {@link ConfigMapping} instance.
        ConfigMapping genericMapping = ConfigMappingLoader.getConfigMapping(MyConfig.class);
        assertNotNull("The returned config mapping must not be null", genericMapping);
        // It must also implement the requested interface.
        assertTrue("The returned object should implement MyConfig", genericMapping instanceof MyConfig);
        MyConfig myConfig = (MyConfig) genericMapping;
        // The returned object should be a dynamic proxy that also implements the interface
        assertThat("The returned object should implement MyConfig", myConfig, Matchers.instanceOf(MyConfig.class));

        // --------------------------------------------------------------------
        // 2. Negative case – a class that is not a config‑mapping
        // --------------------------------------------------------------------
        try {
            ConfigMappingLoader.getConfigMapping(NotMapping.class);
            fail("Expected IllegalArgumentException for a non‑@ConfigMapping type");
        } catch (IllegalArgumentException e) {
            // The message should mention the offending class name
            assertThat(e.getMessage(), Matchers.containsString(NotMapping.class.getName()));
        }
    }
}
