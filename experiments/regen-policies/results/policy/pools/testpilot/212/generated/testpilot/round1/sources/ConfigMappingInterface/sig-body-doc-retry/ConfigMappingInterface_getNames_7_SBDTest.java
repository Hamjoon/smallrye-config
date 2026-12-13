package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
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

    /**
     * Simple configuration mapping used by the test.
     * <p>
     * The interface is declared as a static nested type so that it can be
     * referenced from the test method (local interfaces are not allowed in Java).
     * </p>
     */
    @ConfigMapping(prefix = "my")
    static interface MyConfig extends ConfigMappingInterface {
        // default property – name derived from method name ("my.name")
        String name();

        // another property – name derived from method name ("my.custom")
        String custom();
    }

    @Test
    public void testGetNames() {
        // -----------------------------------------------------------------
        // Create a mock instance of the mapping interface. The static
        // {@code ConfigMappingInterface.getNames()} method works with the
        // runtime type of the instance, not with its behaviour.
        // -----------------------------------------------------------------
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
        assertThat("The property set must contain the derived names",
                allPropertyNames, hasItems("my.name", "my.custom"));
    }
}
