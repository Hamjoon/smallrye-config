package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getNested()}.
 */
public class ConfigMappingInterface_getNested_11_SBTest {

    // A simple config mapping interface with a nested config mapping interface.
    @ConfigMapping(prefix = "outer")
    interface OuterConfig extends ConfigMappingInterface {
        // nested config mapping
        @ConfigMapping(prefix = "inner")
        interface InnerConfig extends ConfigMappingInterface {
        }
    }

    @Test
    public void testGetNested() {
        // Mock the required collaborators
        ConfigMapping configMapping = Mockito.mock(ConfigMapping.class);
        NamingStrategy namingStrategy = Mockito.mock(NamingStrategy.class);

        // Create the ConfigMappingInterface representation for the outer interface.
        // The constructor is package‑private, but this test lives in the same package,
        // so we can instantiate it directly.
        ConfigMappingInterface outer = new ConfigMappingInterface(OuterConfig.class, namingStrategy, configMapping);

        // Invoke the method under test
        List<ConfigMappingInterface> nested = outer.getNested();

        // Verify that exactly one nested mapping is discovered
        assertThat("Nested list size", nested, hasSize(1));

        // The discovered nested mapping should correspond to OuterConfig.InnerConfig
        ConfigMappingInterface inner = nested.get(0);
        // The ConfigMappingInterface API provides getInterfaceClass() to retrieve the underlying class.
        // If that method does not exist, reflection could be used, but the API does expose it.
        assertEquals("Nested interface class", OuterConfig.InnerConfig.class, inner.getInterfaceClass());

        // Additional sanity checks – the naming strategy and config mapping are propagated.
        assertSame("Naming strategy should be the same instance", namingStrategy, inner.getNamingStrategy());
        assertSame("ConfigMapping should be the same instance", configMapping, inner.getConfigMapping());
    }
}
