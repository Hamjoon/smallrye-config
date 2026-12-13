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
    interface MyConfig extends ConfigMappingInterface {
        String name();
    }

    @Test
    public void testGetNames() {
        // Create a proxy that implements the annotated interface.
        ConfigMappingInterface proxy = (ConfigMappingInterface) java.lang.reflect.Proxy.newProxyInstance(
                getClass().getClassLoader(),
                new Class[]{MyConfig.class},
                (p, m, a) -> null);

        // Invoke the default method that delegates to the static implementation.
        Map<String, Map<String, Set<String>>> names = proxy.getNames();

        // The result must never be null.
        assertNotNull("The map returned by getNames() must not be null", names);

        // The map should contain an entry for the prefix defined in the @ConfigMapping annotation.
        assertThat("The map should contain the configured prefix",
                names.keySet(), Matchers.hasItem("my"));
    }
}
