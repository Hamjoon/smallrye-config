package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getNames()}.
 */
public class ConfigMappingInterface_getNames_7_SBDTest {

    @Test
    public void testGetNames() {
        // -----------------------------------------------------------------
        // Define a simple configuration mapping interface that will be used
        // by the static {@code ConfigMappingInterface.getNames()} method.
        // -----------------------------------------------------------------
        @ConfigMapping(prefix = "my")
        interface MyConfig extends ConfigMappingInterface {
            // default property – name derived from method name ("my.name")
            String name();

            // explicit property name – full name will be "my.custom.prop"
            @ConfigMapping.Property(name = "custom.prop")
            String custom();
        }

        // A mock instance is sufficient – the static method works with the
        // runtime type of the instance, not with its behaviour.
        MyConfig config = Mockito.mock(MyConfig.class);

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(config);

        // -----------------------------------------------------------------
        // Basic sanity checks.
        // -----------------------------------------------------------------
        assertNotNull("The returned map must not be null", names);
        assertTrue("The map must contain the prefix 'my'", names.containsKey("my"));

        Map<String, Set<String>> inner = names.get("my");
        assertNotNull("The inner map for prefix 'my' must not be null", inner);
        assertFalse("The inner map must contain at least one group", inner.isEmpty());

        // Collect all property names from all groups.
        Set<String> allPropertyNames = new HashSet<>();
        for (Set<String> groupSet : inner.values()) {
            allPropertyNames.addAll(groupSet);
        }

        // -----------------------------------------------------------------
        // Verify that the expected property names are present.
        // -----------------------------------------------------------------
        assertThat("The property set must contain the derived and explicit names",
                allPropertyNames, hasItems("my.name", "my.custom.prop"));
    }
}
