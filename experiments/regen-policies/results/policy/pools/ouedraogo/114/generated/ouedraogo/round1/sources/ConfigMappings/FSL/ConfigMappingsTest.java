package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* ----------------------------------------------------------------------
     * Helper types used in the tests
     * ---------------------------------------------------------------------- */

    @ConfigMapping(prefix = "app")
    interface WithPrefix {
        String value();
    }

    @ConfigMapping
    interface WithoutPrefix {
        String value();
    }

    static class DummyConfig extends SmallRyeConfig {
        // No additional behaviour needed – we only need an instance that can be passed
        // to the static methods. All interactions in the methods under test are guarded
        // by checks that the supplied set is empty, therefore the concrete behaviour of
        // SmallRyeConfig is irrelevant for these unit tests.
    }

    /* ----------------------------------------------------------------------
     * Tests for ConfigMappings.prefix(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testPrefixBothNonEmpty() {
        assertEquals("my.prefix.foo", ConfigMappings.prefix("my.prefix", "foo"));
    }

    @Test
    public void testPrefixEmptyPrefix() {
        assertEquals("foo", ConfigMappings.prefix("", "foo"));
    }

    @Test
    public void testPrefixEmptyPath() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixPathStartsWithBracket() {
        assertEquals("my.prefix[0].name", ConfigMappings.prefix("my.prefix", "[0].name"));
    }

    /* ----------------------------------------------------------------------
     * Tests for ConfigMappings.getPrefix(...)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPrefixWhenAnnotationPresent() {
        assertEquals("app", ConfigMappings.getPrefix(WithPrefix.class));
    }

    @Test
    public void testGetPrefixWhenAnnotationAbsent() {
        // ConfigMapping without an explicit prefix defaults to an empty string
        assertEquals("", ConfigMappings.getPrefix(WithoutPrefix.class));
    }

    /* ----------------------------------------------------------------------
     * Tests for ConfigClassWithPrefix – equals, hashCode and factory methods
     * ---------------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixFactoryAndAccessors() {
        ConfigClassWithPrefix c1 = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(WithPrefix.class, "app");
        assertSame(WithPrefix.class, c1.getKlass());
        assertEquals("app", c1.getPrefix());

        ConfigClassWithPrefix c2 = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(WithPrefix.class);
        // The default factory should use the annotation value as the prefix
        assertEquals(ConfigMappings.getPrefix(WithPrefix.class), c2.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefixEquality() {
        ConfigClassWithPrefix a = new ConfigClassWithPrefix(WithPrefix.class, "app");
        ConfigClassWithPrefix b = new ConfigClassWithPrefix(WithPrefix.class, "app");
        ConfigClassWithPrefix c = new ConfigClassWithPrefix(WithPrefix.class, "different");
        ConfigClassWithPrefix d = new ConfigClassWithPrefix(WithoutPrefix.class, "app");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // different prefix
        assertFalse(a.equals(c));

        // different class
        assertFalse(a.equals(d));

        // null and unrelated type
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    /* ----------------------------------------------------------------------
     * Tests for registerConfigMappings & registerConfigProperties
     * ---------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new DummyConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should simply return without throwing any exception
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new DummyConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should simply return without throwing any exception
        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void testRegisterConfigMappingsWithNonEmptySetDoesNotThrow() throws Exception {
        SmallRyeConfig config = new DummyConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(new ConfigClassWithPrefix(WithPrefix.class, "app"));

        // The method may add defaults or mappings internally, but we only verify that it
        // completes without throwing a ConfigValidationException.
        ConfigMappings.registerConfigMappings(config, set);
    }

    @Test
    public void testRegisterConfigPropertiesWithNonEmptySetDoesNotThrow() throws Exception {
        SmallRyeConfig config = new DummyConfig();
        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(new ConfigClassWithPrefix(WithoutPrefix.class, ""));

        ConfigMappings.registerConfigProperties(config, set);
    }

    /* ----------------------------------------------------------------------
     * Tests for mappedProperties – basic behaviour with unknown properties
     * ---------------------------------------------------------------------- */

    @Test
    public void testMappedPropertiesWithNoMatchingNamesReturnsEmptySet() {
        ConfigClassWithPrefix cwp = new ConfigClassWithPrefix(WithPrefix.class, "app");
        Set<String> requested = new HashSet<>();
        requested.add("non.existent.property");
        Set<String> result = ConfigMappings.mappedProperties(cwp, requested);
        assertTrue("Result should be empty when no property matches", result.isEmpty());
    }
}
