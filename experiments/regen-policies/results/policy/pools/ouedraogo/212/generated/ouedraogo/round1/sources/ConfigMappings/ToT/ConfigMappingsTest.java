package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigProperties;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* -----------------------------------------------------------------------
     * Helper annotation‑based types used in the tests
     * ----------------------------------------------------------------------- */

    @ConfigMapping(prefix = "dummy")
    interface DummyMapping {
        // No methods – the mapping has no properties
    }

    @ConfigProperties(prefix = "dummy")
    static class DummyProperties {
        // No fields – the properties class has no explicit properties
    }

    /* -----------------------------------------------------------------------
     * Tests for the static prefix utility methods
     * ----------------------------------------------------------------------- */

    @Test
    public void testPrefixWhenPrefixIsEmpty() {
        assertEquals("path", ConfigMappings.prefix("", "path"));
        assertEquals("", ConfigMappings.prefix("", ""));
    }

    @Test
    public void testPrefixWhenPathIsEmpty() {
        assertEquals("prefix", ConfigMappings.prefix("prefix", ""));
    }

    @Test
    public void testPrefixWhenPathIsArrayNotation() {
        assertEquals("prefix[0]", ConfigMappings.prefix("prefix", "[0]"));
        assertEquals("[0]", ConfigMappings.prefix("", "[0]"));
    }

    @Test
    public void testPrefixNormalCase() {
        assertEquals("prefix.path", ConfigMappings.prefix("prefix", "path"));
        assertEquals("a.b.c", ConfigMappings.prefix("a.b", "c"));
    }

    @Test
    public void testPrefixWithStringBuilderParameter() {
        // Re‑use the same StringBuilder to verify that the method does not mutate it incorrectly
        StringBuilder sb = new StringBuilder("base");
        String result = ConfigMappings.prefix("base", "sub", sb);
        assertEquals("base.sub", result);
        // The StringBuilder should now contain the full result
        assertEquals("base.sub", sb.toString());

        // When the path starts with '[' the builder must not insert an extra dot
        sb.setLength(0);
        sb.append("list");
        result = ConfigMappings.prefix("list", "[0]", sb);
        assertEquals("list[0]", result);
        assertEquals("list[0]", sb.toString());

        // Empty prefix – the builder is initialised with an empty string, result must be the path only
        sb.setLength(0);
        result = ConfigMappings.prefix("", "only", sb);
        assertEquals("only", result);
        assertEquals("only", sb.toString());
    }

    /* -----------------------------------------------------------------------
     * Tests for ConfigClass construction, getters and equality
     * ----------------------------------------------------------------------- */

    @Test
    public void testConfigClassConstructorAndGetters() {
        ConfigClass cfg = new ConfigClass(DummyMapping.class, "dummy");
        assertEquals(DummyMapping.class, cfg.getType());
        assertEquals("dummy", cfg.getPrefix());
        // The properties map is built from ConfigMappingLoader; for a mapping without members it should be empty
        assertNotNull(cfg.getProperties());
        assertTrue(cfg.getProperties().isEmpty());
    }

    @Test
    public void testConfigClassEqualsAndHashCode() {
        ConfigClass a = new ConfigClass(DummyMapping.class, "dummy");
        ConfigClass b = new ConfigClass(DummyMapping.class, "dummy");
        ConfigClass c = new ConfigClass(DummyMapping.class, "other");
        ConfigClass d = new ConfigClass(DummyProperties.class, "dummy");

        // Equality based on type and prefix only
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        assertNotEquals(a, c);
        assertNotEquals(a, d);
        assertNotEquals(a, null);
        assertNotEquals(a, "some string");
    }

    @Test
    public void testConfigClassStaticFactoryMethods() {
        // Using the two‑argument factory
        ConfigClass fromFactory = ConfigClass.configClass(DummyMapping.class, "dummy");
        ConfigClass direct = new ConfigClass(DummyMapping.class, "dummy");
        assertEquals(direct, fromFactory);

        // Using the single‑argument factory for an interface annotated with @ConfigMapping
        ConfigClass fromSingle = ConfigClass.configClass(DummyMapping.class);
        assertEquals("dummy", fromSingle.getPrefix());

        // Using the single‑argument factory for a class annotated with @ConfigProperties
        ConfigClass fromProps = ConfigClass.configClass(DummyProperties.class);
        assertEquals("dummy", fromProps.getPrefix());
    }

    /* -----------------------------------------------------------------------
     * Tests for the public registration helpers – they must not throw when the
     * supplied set is empty.
     * ----------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // No exception should be thrown
        ConfigMappings.registerConfigMappings(config, Collections.emptySet());
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNothing() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // No exception should be thrown
        ConfigMappings.registerConfigProperties(config, Collections.emptySet());
    }

    /* -----------------------------------------------------------------------
     * Additional sanity check: register methods with a non‑empty set that
     * contains a valid ConfigClass should not raise an exception either.
     * (The underlying SmallRyeConfig implementation is robust enough for this
     * simple scenario – the mapping has no properties, so no validation is
     * triggered.)
     * ----------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithNonEmptySet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Set<ConfigClass> set = new HashSet<>();
        set.add(new ConfigClass(DummyMapping.class, "dummy"));
        ConfigMappings.registerConfigMappings(config, set);
        // If the method completes, the test passes
    }

    @Test
    public void testRegisterConfigPropertiesWithNonEmptySet() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Set<ConfigClass> set = new HashSet<>();
        set.add(new ConfigClass(DummyProperties.class, "dummy"));
        ConfigMappings.registerConfigProperties(config, set);
        // Completion without exception is sufficient
    }
}
