package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingInterface#getNames(ConfigMappingInterface)}.
 */
public class ConfigMappingInterface_getNames_16_SDTest {

    // a dummy class to act as the mapping class
    static class DummyConfig {}

    @Test
    public void testGetNames() {
        // -----------------------------------------------------------------
        // Prepare a mocked ConfigMappingInterface with two properties:
        //   - one at the root (empty path) named "rootProp"
        //   - one in a nested path "nested" named "nestedProp"
        // -----------------------------------------------------------------
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(cfg.getMappingClass()).thenReturn(DummyConfig.class);
        // naming strategy is not used by the current implementation, but we provide a stub
        Mockito.when(cfg.getNamingStrategy()).thenReturn(ConfigMapping.NamingStrategy.KEBAB_CASE);

        ConfigMappingInterface.Property rootProp = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(rootProp.getPath()).thenReturn("");
        Mockito.when(rootProp.getName()).thenReturn("rootProp");

        ConfigMappingInterface.Property nestedProp = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(nestedProp.getPath()).thenReturn("nested");
        Mockito.when(nestedProp.getName()).thenReturn("nestedProp");

        Mockito.when(cfg.getProperties()).thenReturn(Arrays.asList(rootProp, nestedProp));

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        Map<String, Map<String, Set<String>>> result = ConfigMappingInterface.getNames(cfg);

        // -----------------------------------------------------------------
        // Verify the structure of the returned map
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertEquals("There must be exactly one top‑level entry (the mapping class)", 1, result.size());

        String expectedClassName = DummyConfig.class.getName();
        Map<String, Set<String>> inner = result.get(expectedClassName);
        assertNotNull("Inner map for the mapping class must be present", inner);
        assertEquals("Inner map must contain two distinct paths", 2, inner.size());

        // root (empty) path
        Set<String> rootNames = inner.get("");
        assertNotNull("Root path entry must be present", rootNames);
        assertThat(rootNames, containsInAnyOrder("rootProp"));

        // nested path
        Set<String> nestedNames = inner.get("nested");
        assertNotNull("Nested path entry must be present", nestedNames);
        assertThat(nestedNames, containsInAnyOrder("nestedProp"));
    }
}
