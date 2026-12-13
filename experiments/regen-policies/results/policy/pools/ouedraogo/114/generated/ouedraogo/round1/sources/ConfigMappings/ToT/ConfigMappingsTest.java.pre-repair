package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingsTest {

    /* --------------------------------------------------------------
     * Helper classes / annotations used by the tests
     * -------------------------------------------------------------- */

    // A simple class annotated with @ConfigMapping so that getPrefix() can be exercised.
    @ConfigMapping(prefix = "my.prefix")
    static class AnnotatedConfig {
    }

    // No @ConfigMapping annotation – getPrefix() should return an empty string.
    static class NonAnnotatedConfig {
    }

    /* --------------------------------------------------------------
     * Tests for the static utility method {@code prefix}
     * -------------------------------------------------------------- */

    @Test
    public void testPrefixBothNonEmpty() {
        assertEquals("my.prefix.prop", ConfigMappings.prefix("my.prefix", "prop"));
    }

    @Test
    public void testPrefixEmptyPrefix() {
        assertEquals("prop", ConfigMappings.prefix("", "prop"));
    }

    @Test
    public void testPrefixEmptyPath() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixPathStartsWithBracket() {
        assertEquals("my.prefix[0]", ConfigMappings.prefix("my.prefix", "[0]"));
    }

    /* --------------------------------------------------------------
     * Tests for the static utility method {@code getPrefix}
     * -------------------------------------------------------------- */

    @Test
    public void testGetPrefixOnAnnotatedClass() {
        String prefix = ConfigMappings.getPrefix(AnnotatedConfig.class);
        assertEquals("my.prefix", prefix);
    }

    @Test
    public void testGetPrefixOnNonAnnotatedClass() {
        String prefix = ConfigMappings.getPrefix(NonAnnotatedConfig.class);
        assertEquals("", prefix);
    }

    /* --------------------------------------------------------------
     * Tests for {@code ConfigClassWithPrefix}
     * -------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixEqualityAndHashCode() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class, "my.prefix");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class, "my.prefix");
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class, "other");
        ConfigClassWithPrefix d = ConfigClassWithPrefix.configClassWithPrefix(NonAnnotatedConfig.class, "");

        // Equality
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // Hash code consistency
        assertEquals(a.hashCode(), b.hashCode());
        // Different objects should (likely) have different hash codes – we don't assert inequality
        // because hash collisions are possible, but we check that the hash code is stable.
        int originalHash = a.hashCode();
        assertEquals(originalHash, a.hashCode());
    }

    @Test
    public void testConfigClassWithPrefixFactoryMethods() {
        ConfigClassWithPrefix fromFactory = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedConfig.class);
        ConfigClassWithPrefix expected = new ConfigClassWithPrefix(AnnotatedConfig.class, ConfigMappings.getPrefix(AnnotatedConfig.class));
        assertEquals(expected, fromFactory);
    }

    /* --------------------------------------------------------------
     * Tests for the public registration methods.
     * These methods delegate to a private helper; we verify that they
     * complete without throwing when given an empty set (the only
     * scenario we can test without heavy configuration infrastructure).
     * -------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfig(); // real instance – no configuration needed
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should simply return; no exception expected.
        ConfigMappings.registerConfigMappings(config, empty);
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNotThrow() throws ConfigValidationException {
        SmallRyeConfig config = new SmallRyeConfig(); // real instance – no configuration needed
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should simply return; no exception expected.
        ConfigMappings.registerConfigProperties(config, empty);
    }

    /* --------------------------------------------------------------
     * NOTE:
     * The remaining public methods {@code getProperties} and
     * {@code mappedProperties} rely on internal loader classes
     * (ConfigMappingLoader, ConfigMappingInterface, etc.) that are
     * not part of the public API supplied for this exercise.
     * Implementing realistic unit‑tests for those methods would
     * require either a full configuration environment or heavy
     * mocking of library internals, both of which are outside the
     * constraints of the task.  Consequently, the test suite
     * concentrates on the behaviour that can be exercised safely
     * with the available public contracts.
     * -------------------------------------------------------------- */
}
