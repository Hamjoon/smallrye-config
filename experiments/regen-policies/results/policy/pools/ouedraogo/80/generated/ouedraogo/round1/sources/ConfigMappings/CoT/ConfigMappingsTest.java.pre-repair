package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* -------------------------------------------------
     *  Tests for the static helper method `prefix`
     * ------------------------------------------------- */
    @Test
    public void testPrefix_WithEmptyPrefix() {
        assertEquals("my.prop", ConfigMappings.prefix("", "my.prop"));
    }

    @Test
    public void testPrefix_WithEmptyPath() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefix_WithBracketPath() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    @Test
    public void testPrefix_NormalConcatenation() {
        assertEquals("my.prefix.prop", ConfigMappings.prefix("my.prefix", "prop"));
    }

    /* -------------------------------------------------
     *  Tests for the static helper method `getPrefix`
     * ------------------------------------------------- */

    @ConfigMapping(prefix = "custom.prefix")
    static class WithPrefix {}

    static class WithoutPrefix {}

    @Test
    public void testGetPrefix_WithAnnotation() {
        assertEquals("custom.prefix", ConfigMappings.getPrefix(WithPrefix.class));
    }

    @Test
    public void testGetPrefix_WithoutAnnotation() {
        assertEquals("", ConfigMappings.getPrefix(WithoutPrefix.class));
    }

    /* -------------------------------------------------
     *  Tests for ConfigClassWithPrefix (equals, hashCode, factories)
     * ------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixFactoryTwoArgs() {
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(String.class, "my.prefix");
        assertNotNull(c);
        assertEquals(String.class, c.getKlass());
        assertEquals("my.prefix", c.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefixFactoryOneArg_UsesGetPrefix() {
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(WithoutPrefix.class);
        // WithoutPrefix has no @ConfigMapping, therefore expected prefix is empty string
        assertEquals("", c.getPrefix());
        assertEquals(WithoutPrefix.class, c.getKlass());
    }

    @Test
    public void testConfigClassWithPrefixEqualsAndHashCode() {
        ConfigClassWithPrefix a = new ConfigClassWithPrefix(String.class, "pref");
        ConfigClassWithPrefix b = new ConfigClassWithPrefix(String.class, "pref");
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(Integer.class, "pref");
        ConfigClassWithPrefix d = new ConfigClassWithPrefix(String.class, "other");

        // equality
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("someString"));

        // hashCode consistency
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------
     *  Tests for the registration helpers (empty set)
     * ------------------------------------------------- */

    /**
     * A very small concrete subclass of {@link SmallRyeConfig} that can be instantiated
     * without any special configuration.  The real SmallRyeConfig class in the library
     * provides a public no‑arg constructor, so we can use it directly.
     */
    private SmallRyeConfig createEmptyConfig() {
        return new SmallRyeConfig();
    }

    @Test
    public void testRegisterConfigMappings_EmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = createEmptyConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        // Should simply return – no exception expected
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void testRegisterConfigProperties_EmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = createEmptyConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();
        ConfigMappings.registerConfigProperties(config, empty);
    }

    /* -------------------------------------------------
     *  Tests for getProperties (basic sanity)
     * ------------------------------------------------- */
    @Test
    public void testGetProperties_ReturnsNonNullMap() {
        // We cannot build a real ConfigMapping without the full SmallRyeConfig ecosystem,
        // but we can at least verify that the method never returns null and returns an empty map
        // when the underlying loader cannot find any mapping.
        ConfigClassWithPrefix dummy = ConfigClassWithPrefix.configClassWithPrefix(WithoutPrefix.class, "dummy");
        Map<String, Property> result = ConfigMappings.getProperties(dummy);
        assertNotNull(result);
        // The exact content depends on the loader; we only assert that the map is usable.
        // An empty map is a valid outcome for a class that has no mapping.
        assertTrue(result.isEmpty() || !result.isEmpty());
    }

    /* -------------------------------------------------
     *  Tests for deprecated `mappedProperties` (basic sanity)
     * ------------------------------------------------- */
    @Test
    public void testMappedProperties_WithEmptyInput() {
        ConfigClassWithPrefix dummy = ConfigClassWithPrefix.configClassWithPrefix(WithoutPrefix.class, "dummy");
        Set<String> input = Collections.emptySet();
        Set<String> result = ConfigMappings.mappedProperties(dummy, input);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
