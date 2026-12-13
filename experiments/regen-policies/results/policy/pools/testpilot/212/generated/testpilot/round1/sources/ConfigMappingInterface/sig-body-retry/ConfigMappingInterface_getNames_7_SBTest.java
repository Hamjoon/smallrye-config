package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingInterface#getNames()}.
 */
public class ConfigMappingInterface_getNames_7_SBTest {

    // A simple config‑mapping interface used for the test.
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    // Concrete implementation that extends the helper class and implements the mapping interface.
    static class MyConfigImpl extends ConfigMappingInterface implements MyConfig {
        @Override
        public String name() {
            return null; // not used in this test
        }
    }

    @Test
    public void testGetNames() {
        // Create an instance that provides the default implementation of getNames().
        ConfigMappingInterface proxy = new MyConfigImpl();

        // Invoke the method that returns the mapping names.
        Map<String, Map<String, Set<String>>> names = proxy.getNames();

        // The result must never be null.
        assertNotNull("The map returned by getNames() must not be null", names);

        // The map should contain an entry for the prefix defined in the @ConfigMapping annotation.
        assertThat("The map should contain the configured prefix",
                names.keySet(), Matchers.hasItem("my"));
    }
}
