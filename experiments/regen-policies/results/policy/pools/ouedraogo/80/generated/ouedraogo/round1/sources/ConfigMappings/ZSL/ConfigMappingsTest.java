package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValidationException;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Unit tests for {@link ConfigMappings}.
 *
 * The tests focus on the pure‑utility methods (prefix handling, prefix extraction from annotations,
 * and the {@link ConfigClassWithPrefix} value object) and on the registration helpers to ensure
 * that they behave correctly when given empty or non‑empty sets.
 *
 * Because the real {@code SmallRyeConfig} implementation performs a lot of internal work
 * (loading mappings, building default values, etc.) we avoid deep integration testing.
 * Instead we verify that the public contract – no exception for empty sets and successful
 * execution for a minimal mapping class – holds.
 */
public class ConfigMappingsTest {

    /* ---------------------------------------------------------------------- */
    /*  Helper classes used for the tests                                    */
    /* ---------------------------------------------------------------------- */

    @ConfigMapping(prefix = "my.prefix")
    public interface AnnotatedMapping {
        // No methods – the mapping is deliberately empty to keep the test lightweight.
    }

    public interface NonAnnotatedMapping {
        // Empty interface without @ConfigMapping
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the static prefix handling method                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testPrefixWhenPrefixIsEmpty() {
        assertEquals("property", ConfigMappings.prefix("", "property"));
    }

    @Test
    public void testPrefixWhenPathIsEmpty() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixWithNormalPath() {
        assertEquals("my.prefix.prop", ConfigMappings.prefix("my.prefix", "prop"));
    }

    @Test
    public void testPrefixWithArrayNotation() {
        // When the path starts with '[' we must not insert an extra dot.
        assertEquals("my.prefix[0].name", ConfigMappings.prefix("my.prefix", "[0].name"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for extracting the prefix from a @ConfigMapping annotation     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetPrefixFromAnnotatedClass() {
        String prefix = ConfigMappings.getPrefix(AnnotatedMapping.class);
        assertEquals("my.prefix", prefix);
    }

    @Test
    public void testGetPrefixFromNonAnnotatedClassReturnsEmptyString() {
        String prefix = ConfigMappings.getPrefix(NonAnnotatedMapping.class);
        assertEquals("", prefix);
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for ConfigClassWithPrefix value object                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixFactoryMethods() {
        ConfigClassWithPrefix withExplicit = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class, "explicit");
        ConfigClassWithPrefix withDefault = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class);

        assertEquals(AnnotatedMapping.class, withExplicit.getKlass());
        assertEquals("explicit", withExplicit.getPrefix());

        // The default factory should use the annotation‑derived prefix
        assertEquals(AnnotatedMapping.class, withDefault.getKlass());
        assertEquals("my.prefix", withDefault.getPrefix());
    }

    @Test
    public void testConfigClassWithPrefixEqualityAndHashCode() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class, "p");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class, "p");
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class, "different");
        ConfigClassWithPrefix d = ConfigClassWithPrefix.configClassWithPrefix(NonAnnotatedMapping.class, "p");

        // Equality
        assertTrue(a.equals(b));
        assertFalse(a.equals(c));
        assertFalse(a.equals(d));
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());
        // Different objects may have different hash codes – we only assert that they are *not* equal
        assertNotEquals(a.hashCode(), c.hashCode());
        assertNotEquals(a.hashCode(), d.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /*  Tests for the registration helper methods                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();
        Set<ConfigClassWithPrefix> empty = Collections.emptySet();

        // Should complete without throwing any exception
        ConfigMappings.registerConfigMappings(config, empty);
        ConfigMappings.registerConfigProperties(config, empty);
    }

    @Test
    public void testRegisterConfigMappingsWithMinimalMapping() throws Exception {
        SmallRyeConfig config = new SmallRyeConfig();

        // Use the factory that derives the prefix from the annotation
        ConfigClassWithPrefix mapping = ConfigClassWithPrefix.configClassWithPrefix(AnnotatedMapping.class);

        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(mapping);

        // The call should succeed – if the underlying mapping processing fails,
        // a ConfigValidationException would be thrown and the test would fail.
        ConfigMappings.registerConfigMappings(config, set);
        ConfigMappings.registerConfigProperties(config, set);
    }

    @Test
    public void testRegisterConfigMappingsPropagatesConfigValidationException() {
        SmallRyeConfig config = new SmallRyeConfig();

        // Create a mapping class that is *intentionally* invalid for the SmallRyeConfig
        // loader. An empty interface without @ConfigMapping will cause the loader to
        // be unable to determine a prefix and therefore should lead to a validation
        // error when the builder attempts to create mappings.
        ConfigClassWithPrefix invalidMapping = ConfigClassWithPrefix.configClassWithPrefix(NonAnnotatedMapping.class, "invalid");

        Set<ConfigClassWithPrefix> set = new HashSet<>();
        set.add(invalidMapping);

        try {
            ConfigMappings.registerConfigMappings(config, set);
            // If no exception is thrown, the test fails because we expected validation to happen.
            fail("Expected ConfigValidationException to be thrown for an invalid mapping");
        } catch (ConfigValidationException e) {
            // Expected path – we simply assert that at least one problem is reported.
            assertTrue("At least one validation problem should be present", e.getProblemCount() > 0);
        }
    }
}
