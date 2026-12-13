package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

public class ConfigMappingProviderTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Minimal {@link ConfigSource} implementation that returns no properties.
     */
    static class EmptyConfigSource implements ConfigSource {
        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String name) {
            return null;
        }

        @Override
        public String getName() {
            return "empty";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }

    /**
     * Dummy configuration‑mapping class – it does not need any special
     * annotations for the tests that only verify builder behaviour and the
     * static utility methods.
     */
    static class DummyMapping {
        // no members
    }

    // -------------------------------------------------------------------------
    // 1.  Public method signatures (extracted from the source)
    // -------------------------------------------------------------------------
    // Builder builder()
    // Map<Class<?>, Map<String, ConfigMappingObject>> mapConfiguration(SmallRyeConfig)
    //   throws ConfigValidationException
    // static boolean isEnvPropertyInRoot(String envProperty, String root)
    // static List<Integer> indexOfDashes(String mappedProperty, String envProperty)

    // Builder public methods (used in tests):
    // Builder addRoot(String prefix, Class<?> type)
    // Builder keys(Set<String> keys)
    // Builder names(Map<String, Map<String, Set<String>>> names)
    // Builder ignoredPath(String ignoredPath)
    // Builder validateUnknown(boolean validateUnknown)
    // Builder registerDefaults(SmallRyeConfigBuilder configBuilder)
    // ConfigMappingProvider build()

    // -------------------------------------------------------------------------
    // 2.  Basic tests for each public method
    // -------------------------------------------------------------------------

    @Test
    public void testBuilderAddRootAndBuildEmptyProvider() {
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .addRoot("dummy", DummyMapping.class)
                .build();

        // The provider must contain the root we added
        assertNotNull(provider);
        // mapConfiguration with an empty config should return a non‑null map (maybe empty)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new EmptyConfigSource())
                .build();

        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        // Because we added a root but there is no actual mapping data, the implementation
        // will end up with an empty roots map after the internal processing, thus we
        // expect an empty map rather than a NullPointerException.
        assertNotNull(result);
        // The map may be empty; the exact content is not important for this basic test.
    }

    @Test
    public void testMapConfigurationReturnsEmptyWhenNoRoots() {
        ConfigMappingProvider provider = ConfigMappingProvider.builder().build();

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new EmptyConfigSource())
                .build();

        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        assertNotNull(result);
        assertTrue("Result should be empty when provider has no roots", result.isEmpty());
    }

    @Test
    public void testIsEnvPropertyInRootSimpleMatch() {
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my.root", "my.root"));
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my.root.prop", "my.root"));
        assertFalse(ConfigMappingProvider.isEnvPropertyInRoot("my.other", "my.root"));
    }

    @Test
    public void testIsEnvPropertyInRootWithDashAndBracket() {
        // dash in root should match dot or dash in env property
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my-root.prop", "my-root"));
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my.root.prop", "my-root"));
        // bracket handling
        assertTrue(ConfigMappingProvider.isEnvPropertyInRoot("my.root[0].value", "my.root"));
        assertFalse(ConfigMappingProvider.isEnvPropertyInRoot("my.roo[0].value", "my.root"));
    }

    @Test
    public void testIndexOfDashesSimple() {
        // No dashes needed
        assertNull(ConfigMappingProvider.indexOfDashes("foo.bar", "foo.bar"));
        // One dash to replace
        List<Integer> indexes = ConfigMappingProvider.indexOfDashes("foo-bar.baz", "foo.bar.baz");
        assertNotNull(indexes);
        assertEquals(1, indexes.size());
        assertEquals(Integer.valueOf(3), indexes.get(0)); // position of '.' that must become '-'
    }

    @Test
    public void testIndexOfDashesWithWildcardAndCollection() {
        // wildcard (*) handling
        List<Integer> result = ConfigMappingProvider.indexOfDashes("my.*.name", "my.foo.name");
        assertNull(result); // because there is no dash to replace, method returns null

        // collection handling (skip index)
        List<Integer> coll = ConfigMappingProvider.indexOfDashes("my.list[0].value", "my.list[0].value");
        assertNull(coll);
    }

    @Test
    public void testBuilderValidateUnknownFlag() {
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .validateUnknown(false)
                .build();

        // Use reflection to read the private field (allowed in test)
        try {
            java.lang.reflect.Field f = ConfigMappingProvider.class.getDeclaredField("validateUnknown");
            f.setAccessible(true);
            boolean flag = (boolean) f.get(provider);
            assertFalse("validateUnknown flag should be false", flag);
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    @Test
    public void testBuilderIgnoredPathCollectsValues() {
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .ignoredPath("some.path")
                .ignoredPath("other.path")
                .build();

        try {
            java.lang.reflect.Field f = ConfigMappingProvider.class.getDeclaredField("ignoredPaths");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> ignored = (List<String>) f.get(provider);
            assertThat(ignored, containsInAnyOrder("some.path", "other.path"));
        } catch (Exception e) {
            fail("Reflection error: " + e);
        }
    }

    // -------------------------------------------------------------------------
    // 3.  Edge‑case / exception tests
    // -------------------------------------------------------------------------

    @Test(expected = ConfigValidationException.class)
    public void testMapConfigurationThrowsWhenProblemsDetected() {
        // Build a provider with a root that will definitely cause a validation problem:
        // We use a dummy root and then trigger validation by setting the
        // SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN property to true and providing
        // an unknown path via ignoredPaths.
        ConfigMappingProvider.Builder builder = ConfigMappingProvider.builder()
                .addRoot("test", DummyMapping.class)
                .ignoredPath("unknown.path")
                .validateUnknown(true);

        ConfigMappingProvider provider = builder.build();

        // Create a config that reports validate‑unknown = true.
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withDefaultValue(SmallRyeConfig.SMALLRYE_CONFIG_MAPPING_VALIDATE_UNKNOWN, "true")
                .withSources(new EmptyConfigSource())
                .build();

        // The provider will call context.reportUnknown(ignoredPaths) which will
        // generate a problem, leading to ConfigValidationException.
        provider.mapConfiguration(config);
    }

    @Test
    public void testIndexOfDashesReturnsNullWhenMappedLongerThanEnv() {
        List<Integer> result = ConfigMappingProvider.indexOfDashes("very.long.mapped.property", "short");
        assertNull(result);
    }

    @Test
    public void testIsEnvPropertyInRootReturnsFalseWhenRootLonger() {
        assertFalse(ConfigMappingProvider.isEnvPropertyInRoot("short", "a.very.long.root"));
    }

    // -------------------------------------------------------------------------
    // 4.  Comprehensive test that runs through the whole flow with a simple
    //     mapping (no actual mapping logic, just ensures no unexpected exceptions)
    // -------------------------------------------------------------------------

    @Test
    public void testFullProviderFlowWithSimpleRoot() {
        ConfigMappingProvider provider = ConfigMappingProvider.builder()
                .addRoot("", DummyMapping.class)   // root "" means “match all”
                .build();

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new EmptyConfigSource())
                .build();

        // Should not throw any exception and return a (possibly empty) map
        Map<Class<?>, Map<String, ConfigMappingObject>> result = provider.mapConfiguration(config);
        assertNotNull(result);
    }
}
