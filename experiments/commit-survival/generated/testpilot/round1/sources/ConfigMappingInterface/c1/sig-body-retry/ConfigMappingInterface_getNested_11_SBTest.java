package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_11_SBTest {

    // A simple config mapping interface with a nested config mapping interface.
    @ConfigMapping(prefix = "outer")
    interface OuterConfig {
        // nested config mapping
        @ConfigMapping(prefix = "inner")
        interface InnerConfig {
        }
    }

    @Test
    public void testGetNested() throws Exception {
        // Mock the required collaborators
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        NamingStrategy namingStrategy = Mockito.mock(NamingStrategy.class);

        // Create the ConfigMappingInterface representation for the outer interface.
        // The constructor is package‑private, but this test lives in the same package,
        // so we can instantiate it directly.
        ConfigMappingInterface outer = new ConfigMappingInterface(
                OuterConfig.class,
                configMapping,
                namingStrategy);

        // Invoke the method under test
        List<ConfigMappingInterface> nested = outer.getNested();

        // Verify that exactly one nested mapping is discovered
        assertThat("Nested list size", nested, hasSize(1));

        // The discovered nested mapping should correspond to OuterConfig.InnerConfig
        ConfigMappingInterface inner = nested.get(0);

        // Use reflection to obtain the underlying interface class (the API does not expose a public getter).
        Field ifaceField = ConfigMappingInterface.class.getDeclaredField("interfaceClass");
        ifaceField.setAccessible(true);
        Class<?> innerClass = (Class<?>) ifaceField.get(inner);

        assertEquals("Nested interface class", OuterConfig.InnerConfig.class, innerClass);
    }
}
