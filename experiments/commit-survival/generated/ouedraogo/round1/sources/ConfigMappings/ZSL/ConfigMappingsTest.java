package io.smallrye.config;

import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappingInterface.GroupProperty;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.CollectionProperty;
import io.smallrye.config.ConfigMappingInterface.PrimitiveProperty;
import io.smallrye.config.ConfigMappingInterface.OptionalProperty;
import io.smallrye.config.ConfigMappingInterface.MapProperty;
import io.smallrye.config.ConfigMappingInterface.MayBeOptionalProperty;
import io.smallrye.config.ConfigMappingInterface.DefaultMethodProperty;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingsTest {

    /* -------------------------------------------------------------
     * Helper configuration mapping interfaces used in the tests
     * ------------------------------------------------------------- */

    @ConfigMapping(prefix = "custom")
    public interface CustomConfig {
        // No properties – the mapping is intentionally empty
        // The purpose is to exercise the code paths that handle an
        // interface with zero properties.
    }

    @ConfigMapping
    public interface DefaultPrefixConfig {
        // No explicit prefix – the default (empty) prefix is used.
    }

    /* -------------------------------------------------------------
     * Tests for the static utility method getPrefix()
     * ------------------------------------------------------------- */

    @Test
    public void testGetPrefixFromAnnotatedInterface() {
        String prefix = ConfigMappings.getPrefix(CustomConfig.class);
        assertEquals("custom", prefix);
    }

    @Test
    public void testGetPrefixFromInterfaceWithoutAnnotation() {
        String prefix = ConfigMappings.getPrefix(DefaultPrefixConfig.class);
        assertEquals("", prefix);
    }

    /* -------------------------------------------------------------
     * Tests for ConfigClassWithPrefix equals() / hashCode()
     * ------------------------------------------------------------- */

    @Test
    public void testConfigClassWithPrefixEquality() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class, "custom");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class, "custom");
        ConfigClassWithPrefix c = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class, "other");

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Different prefix -> not equal
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));
    }

    @Test
    public void testConfigClassWithPrefixHashCodeConsistency() {
        ConfigClassWithPrefix a = ConfigClassWithPrefix.configClassWithPrefix(DefaultPrefixConfig.class, "");
        ConfigClassWithPrefix b = ConfigClassWithPrefix.configClassWithPrefix(DefaultPrefixConfig.class, "");

        assertEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------------------
     * Tests for property extraction helpers when the mapping is empty
     * ------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyGroupForEmptyMapping() {
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class);
        Map<Class<?>, Map<String, Map<String, Property>>> properties = ConfigMappings.getProperties(configClass);

        // The outer map must contain exactly one entry – the mapping class
        assertThat(properties.keySet(), contains(CustomConfig.class));

        // The inner map must contain exactly one group – the prefix itself
        Map<String, Map<String, Property>> groups = properties.get(CustomConfig.class);
        assertThat(groups.keySet(), contains("custom"));

        // The group map must be empty because the interface has no properties
        Map<String, Property> groupProps = groups.get("custom");
        assertTrue(groupProps.isEmpty());
    }

    @Test
    public void testGetNamesReflectsEmptyGroup() {
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class);
        Map<String, Map<String, Set<String>>> names = ConfigMappings.getNames(configClass);

        // One entry keyed by the fully‑qualified class name
        assertThat(names.keySet(), contains(CustomConfig.class.getName()));

        Map<String, Set<String>> groups = names.get(CustomConfig.class.getName());
        // One group keyed by the prefix
        assertThat(groups.keySet(), contains("custom"));
        // The set of property names for that group is empty
        assertTrue(groups.get("custom").isEmpty());
    }

    @Test
    public void testGetKeysReturnsEmptySetForEmptyMapping() {
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class);
        Set<String> keys = ConfigMappings.getKeys(configClass);
        assertTrue(keys.isEmpty());
    }

    @Test
    public void testGetDefaultsReturnsEmptyMapForEmptyMapping() {
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class);
        Map<String, String> defaults = ConfigMappings.getDefaults(configClass);
        assertTrue(defaults.isEmpty());
    }

    @Test
    public void testMappedPropertiesFiltersOnlyKnownProperties() {
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.configClassWithPrefix(CustomConfig.class);
        Set<String> supplied = new HashSet<>(Arrays.asList(
                "custom.someProp",
                "custom.other",
                "unrelated.prop"
        ));
        Set<String> mapped = ConfigMappings.mappedProperties(configClass, supplied);

        // Because the mapping defines no properties, the result must be empty
        assertTrue(mapped.isEmpty());
    }

    /* -------------------------------------------------------------
     * Tests for registerConfigMappings / registerConfigProperties
     *
     * These tests verify that when the supplied set of config classes is
     * empty, the method returns without interacting with the SmallRyeConfig
     * instance.  Full registration (non‑empty set) would require a deep
     * configuration of the SmallRyeConfig internals, which is outside the
     * scope of a unit test that must avoid mocking library internals.
     * ------------------------------------------------------------- */

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNotTouchConfig() throws Exception {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Should complete without throwing and without any interaction
        ConfigMappings.registerConfigMappings(config, emptySet);
        Mockito.verifyZeroInteractions(config);
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNotTouchConfig() throws Exception {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        ConfigMappings.registerConfigProperties(config, emptySet);
        Mockito.verifyZeroInteractions(config);
    }

    /* -------------------------------------------------------------
     * Additional sanity check: getPrefix when annotation is missing
     * ------------------------------------------------------------- */

    @Test
    public void testGetPrefixWhenAnnotationMissingReturnsEmptyString() {
        String prefix = ConfigMappings.getPrefix(DefaultPrefixConfig.class);
        assertEquals("", prefix);
    }
}
