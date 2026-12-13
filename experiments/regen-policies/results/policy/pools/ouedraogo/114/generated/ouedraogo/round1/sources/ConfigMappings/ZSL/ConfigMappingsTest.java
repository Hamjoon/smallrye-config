package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings}.
 */
public class ConfigMappingsTest {

    // ------------------------------------------------------------------------
    // Helper classes for annotation based tests
    // ------------------------------------------------------------------------

    @ConfigMapping(prefix = "annotated.prefix")
    public static class AnnotatedConfig {
        // empty
    }

    @ConfigMapping
    public static class DefaultPrefixConfig {
        // empty
    }

    public static class NoAnnotationConfig {
        // empty
    }

    // ------------------------------------------------------------------------
    // Tests for the private static helper methods (exposed via reflection)
    // ------------------------------------------------------------------------

    @Test
    public void testPrefixWhenBothEmpty() {
        assertEquals("", ConfigMappings.prefix("", ""));
    }

    @Test
    public void testPrefixWhenPrefixEmpty() {
        assertEquals("my.path", ConfigMappings.prefix("", "my.path"));
    }

    @Test
    public void testPrefixWhenPathEmpty() {
        assertEquals("my.prefix", ConfigMappings.prefix("my.prefix", ""));
    }

    @Test
    public void testPrefixWhenPathStartsWithBracket() {
        assertEquals("my.prefix[0].name", ConfigMappings.prefix("my.prefix", "[0].name"));
    }

    @Test
    public void testPrefixNormalConcatenation() {
        assertEquals("my.prefix.sub.path", ConfigMappings.prefix("my.prefix", "sub.path"));
    }

    // ------------------------------------------------------------------------
    // Tests for getPrefix()
    // ------------------------------------------------------------------------

    @Test
    public void testGetPrefixWhenAnnotationPresent() {
        String prefix = ConfigMappings.getPrefix(AnnotatedConfig.class);
        assertEquals("annotated.prefix", prefix);
    }

    @Test
    public void testGetPrefixWhenAnnotationHasDefaultPrefix() {
        // When @ConfigMapping is present without explicit prefix, the default is an empty string
        String prefix = ConfigMappings.getPrefix(DefaultPrefixConfig.class);
        assertEquals("", prefix);
    }

    @Test
    public void testGetPrefixWhenNoAnnotation() {
        String prefix = ConfigMappings.getPrefix(NoAnnotationConfig.class);
        assertEquals("", prefix);
    }

    // ------------------------------------------------------------------------
    // Tests for ConfigClassWithPrefix equals() and hashCode()
    // ------------------------------------------------------------------------

    @Test
    public void testConfigClassWithPrefixEquality() {
        ConfigMappings.ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "some.prefix");
        ConfigMappings.ConfigClassWithPrefix b = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "some.prefix");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testConfigClassWithPrefixInequalityDifferentPrefix() {
        ConfigMappings.ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "prefix.one");
        ConfigMappings.ConfigClassWithPrefix b = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "prefix.two");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testConfigClassWithPrefixInequalityDifferentClass() {
        ConfigMappings.ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "same.prefix");
        ConfigMappings.ConfigClassWithPrefix b = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(NoAnnotationConfig.class, "same.prefix");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testConfigClassWithPrefixEqualsNullAndOtherObject() {
        ConfigMappings.ConfigClassWithPrefix a = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, "any");
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));
    }

    // ------------------------------------------------------------------------
    // Tests for registerConfigMappings and registerConfigProperties with empty set
    // ------------------------------------------------------------------------

    private SmallRyeConfig mockConfig;

    @Before
    public void setUp() {
        // SmallRyeConfig is a concrete class, safe to mock with Mockito
        mockConfig = Mockito.mock(SmallRyeConfig.class);
    }

    @Test
    public void testRegisterConfigMappingsWithEmptySetDoesNothing() throws Exception {
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Should not throw any exception
        ConfigMappings.registerConfigMappings(mockConfig, emptySet);

        // Verify that no interaction with the config occurred
        Mockito.verifyZeroInteractions(mockConfig);
    }

    @Test
    public void testRegisterConfigPropertiesWithEmptySetDoesNothing() throws Exception {
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Should not throw any exception
        ConfigMappings.registerConfigProperties(mockConfig, emptySet);

        // Verify that no interaction with the config occurred
        Mockito.verifyZeroInteractions(mockConfig);
    }

    // ------------------------------------------------------------------------
    // Defensive test: ensure that passing a non‑empty set triggers the internal
    // mapConfiguration logic (we cannot verify its effects without the full
    // infrastructure, but we can assert that no exception is thrown for a simple
    // mapping class).
    // ------------------------------------------------------------------------

    @Test
    public void testRegisterConfigMappingsWithNonEmptySetDoesNotThrow() throws Exception {
        // Create a set with a single ConfigClassWithPrefix for a class that has a @ConfigMapping annotation.
        ConfigMappings.ConfigClassWithPrefix entry = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, ConfigMappings.getPrefix(AnnotatedConfig.class));

        Set<ConfigMappings.ConfigClassWithPrefix> set = new HashSet<>();
        set.add(entry);

        // The method may internally interact with the SmallRyeConfig; we use a mock to avoid side effects.
        // The expectation is simply that no ConfigValidationException is thrown for the happy path.
        ConfigMappings.registerConfigMappings(mockConfig, set);
    }

    @Test
    public void testRegisterConfigPropertiesWithNonEmptySetDoesNotThrow() throws Exception {
        ConfigMappings.ConfigClassWithPrefix entry = ConfigMappings.ConfigClassWithPrefix
                .configClassWithPrefix(AnnotatedConfig.class, ConfigMappings.getPrefix(AnnotatedConfig.class));

        Set<ConfigMappings.ConfigClassWithPrefix> set = new HashSet<>();
        set.add(entry);

        ConfigMappings.registerConfigProperties(mockConfig, set);
    }
}
