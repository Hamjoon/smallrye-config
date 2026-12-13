package io.smallrye.config;

import io.smallrye.config.ConfigMappingProvider.Builder;
import io.smallrye.config.ConfigMappingProvider;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingProviderTest {

    // -----------------------------------------------------------------------
    // Helper dummy class used for builder.addRoot()
    // -----------------------------------------------------------------------
    public static class DummyMapping {
        // No content needed – just a placeholder type
    }

    // -----------------------------------------------------------------------
    // Tests for the static helper method isEnvPropertyInRoot
    // -----------------------------------------------------------------------
    @Test
    public void testIsEnvPropertyInRootExactMatch() {
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my.root", "my.root"));
    }

    @Test
    public void testIsEnvPropertyInRootSimplePositive() {
        // root contains a dash, env uses dot – should match
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("foo.bar", "foo-bar"));
    }

    @Test
    public void testIsEnvPropertyInRootSimpleNegative() {
        // Different root, should not match
        assertFalse(ConfigMappingProvider.isEnvPropertyInRoot("foo.bar", "baz-qux"));
    }

    @Test
    public void testIsEnvPropertyInRootWithArrayNotation() {
        // root "list[0]" matches env "list[0].name"
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("list[0].name", "list[0]"));
    }

    @Test
    public void testIsEnvPropertyInRootWithQuotedSegment() {
        // quoted segment after dot should still be accepted
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("foo.bar.\"baz\"", "foo-bar"));
    }

    // -----------------------------------------------------------------------
    // Tests for the static helper method indexOfDashes
    // -----------------------------------------------------------------------
    @Test
    public void testIndexOfDashesSimpleDash() {
        // mapped: foo-bar.baz , env: foo.bar.baz
        List<Integer> result = ConfigMappingProvider.indexOfDashes("foo-bar.baz", "foo.bar.baz");
        assertNotNull(result);
        assertEquals(Collections.singletonList(3), result);
    }

    @Test
    public void testIndexOfDashesNoDash() {
        // Both strings identical – no dash positions expected (null)
        List<Integer> result = ConfigMappingProvider.indexOfDashes("foo.bar", "foo.bar");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashesMultipleDashes() {
        // mapped: a-b.c-d , env: a.b.c.d
        List<Integer> result = ConfigMappingProvider.indexOfDashes("a-b.c-d", "a.b.c.d");
        assertNotNull(result);
        // positions of the two dashes: after 'a' (index 1) and after 'c' (index 5)
        assertEquals(Arrays.asList(1, 5), result);
    }

    @Test
    public void testIndexOfDashesWildcard() {
        // mapped contains a wildcard, should skip map segment and return null (no dashes)
        List<Integer> result = ConfigMappingProvider.indexOfDashes("foo.*.baz", "foo.qux.baz");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashesCollection() {
        // mapped contains collection syntax, should handle correctly and return null
        List<Integer> result = ConfigMappingProvider.indexOfDashes("list[0].name", "list[0].name");
        assertNull(result);
    }

    // -----------------------------------------------------------------------
    // Tests for the Builder and ConfigMappingProvider basic behavior
    // -----------------------------------------------------------------------
    @Test
    public void testBuilderAddRootAndValidateUnknownFlag() throws Exception {
        Builder builder = ConfigMappingProvider.builder()
                .addRoot("my.prefix", DummyMapping.class)
                .validateUnknown(false);

        ConfigMappingProvider provider = builder.build();

        // Use reflection to verify the internal validateUnknown flag
        Field validateUnknownField = ConfigMappingProvider.class.getDeclaredField("validateUnknown");
        validateUnknownField.setAccessible(true);
        boolean flag = (boolean) validateUnknownField.get(provider);
        assertFalse("validateUnknown should be false as set via builder", flag);
    }

    @Test
    public void testBuilderIgnoredPathAccumulation() throws Exception {
        Builder builder = ConfigMappingProvider.builder()
                .ignoredPath("some.path")
                .ignoredPath("other.path");

        ConfigMappingProvider provider = builder.build();

        // Verify that the ignoredPaths list inside the provider contains both entries
        Field ignoredPathsField = ConfigMappingProvider.class.getDeclaredField("ignoredPaths");
        ignoredPathsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<String> ignored = (List<String>) ignoredPathsField.get(provider);
        assertEquals(2, ignored.size());
        assertTrue(ignored.contains("some.path"));
        assertTrue(ignored.contains("other.path"));
    }

    @Test
    public void testMapConfigurationWithNoRootsReturnsEmptyMap() {
        // Build a provider with no roots
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();

        // Build a minimal SmallRyeConfig (default configuration is fine)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // Expect an empty map and no exception
        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testMapConfigurationThrowsConfigValidationExceptionOnProblems() {
        // This test forces a validation problem by using a custom ConfigMappingContext
        // that reports a problem. Since ConfigMappingContext is package‑private and
        // cannot be instantiated directly, we simulate the situation by creating a
        // provider with a root that will cause the internal context to report a problem.
        // The SmallRyeConfig built below contains a property that does not match any
        // mapping, and we enable validation of unknown properties.

        Builder builder = ConfigMappingProvider.builder()
                .addRoot("valid.prefix", DummyMapping.class) // a root that exists
                .validateUnknown(true); // ensure unknown validation is active

        ConfigMappingProvider provider = builder.build();

        // Create a SmallRyeConfig with a property that is not part of the mapping.
        // The property name "unknown.prop" will be considered unknown.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue("unknown.prop", "value")
                .build();

        try {
            provider.mapConfiguration(config);
            fail("Expected ConfigValidationException due to unknown property");
        } catch (ConfigValidationException e) {
            // Verify that at least one problem is reported
            assertTrue(e.getProblemCount() > 0);
        }
    }

    // -----------------------------------------------------------------------
    // Additional sanity check for Builder.keys and Builder.names default handling
    // -----------------------------------------------------------------------
    @Test
    public void testBuilderGeneratesKeysAndNamesWhenEmpty() {
        // No explicit keys or names are provided – builder should populate them
        Builder builder = ConfigMappingProvider.builder()
                .addRoot("test.prefix", DummyMapping.class);

        ConfigMappingProvider provider = builder.build();

        // The internal maps should have been populated; we verify via reflection
        Field namesField = ConfigMappingProvider.class.getDeclaredField("names");
        namesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Map<String, Set<String>>> names = (Map<String, Map<String, Set<String>>>) namesField.get(provider);
        assertNotNull("Names map should have been populated by the builder", names);
        assertFalse("Names map should not be empty", names.isEmpty());

        Field rootsField = ConfigMappingProvider.class.getDeclaredField("roots");
        rootsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, List<Class<?>>> roots = (Map<String, List<Class<?>>>) rootsField.get(provider);
        assertNotNull("Roots map should have been populated by the builder", roots);
        assertFalse("Roots map should contain the added root", roots.isEmpty());
    }
}
