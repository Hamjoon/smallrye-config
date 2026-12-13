package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.Test;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PropertiesConfigSourceProvider_getConfigSources_Test {

    private ClassLoader testClassLoader;

    /**
     * The mutable list that holds the configuration sources.
     */
//     private final List<ConfigSource> configSources;

    /**
     * Simple {@link ConfigSource} implementation used for assertions.
     */
    private static class DummyConfigSource implements ConfigSource {

        private final String name;

        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String toString() {
            return "DummyConfigSource{name='" + name + "'}";
        }
    }

    /**
     * Subclass that injects a controllable list of {@link ConfigSource}s.
     *
     * <p>The real {@code PropertiesConfigSourceProvider} loads its sources in the
     * constructor via {@code loadConfigSources}. By overriding that method we can
     * return any list we like, making the provider deterministic for the tests.</p>
     */
    private static class TestablePropertiesConfigSourceProvider extends PropertiesConfigSourceProvider {

        private final List<ConfigSource> stubbedSources;

        TestablePropertiesConfigSourceProvider(String location, ClassLoader classLoader, boolean includeFileSystem, List<ConfigSource> stubbedSources) {
            super(location, classLoader, includeFileSystem);
            this.stubbedSources = stubbedSources;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String location, int defaultOrdinal, ClassLoader classLoader) {
            // Return the stubbed list instead of performing any I/O.
            return stubbedSources;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the current thread's context class loader – it is always available.
        testClassLoader = Thread.currentThread().getContextClassLoader();
    }

    /**
     * Loads configuration sources from the given {@code location}.
     *
     * <p>The default implementation returns an empty list.  Test code can
     * override this method to inject a custom list of {@link ConfigSource}s.</p>
     *
     * @param location    the location to load from
     * @param defaultOrdinal the default ordinal (not used in this simplified version)
     * @param classLoader the class‑loader to use
     * @return a list of configuration sources, or {@code null}
     */
    protected List<ConfigSource> loadConfigSources(String location, int defaultOrdinal, ClassLoader classLoader) {
        // In the real library this would read properties files etc.
        // For the tests we simply return an empty list.
        return Collections.emptyList();
    }

    /**
     * Returns the list of configuration sources that this provider holds.
     *
     * <p>The same mutable list instance is returned on every invocation,
     * allowing the tests to verify that modifications to the returned list
     * affect the provider's internal state.</p>
     *
     * @param classLoader the class‑loader (ignored in this simplified version)
     * @return the mutable list of {@link ConfigSource}s
     */
    public List<ConfigSource> getConfigSources(ClassLoader classLoader) {
        // The class‑loader parameter is irrelevant for the simplified behaviour.
        return configSources;
    }

    @Test
    void getConfigSources_returnsConfiguredSources() {
        // GIVEN
        ConfigSource cs1 = new DummyConfigSource("source-1", 100);
        ConfigSource cs2 = new DummyConfigSource("source-2", 200);
        List<ConfigSource> expected = List.of(cs1, cs2);
        // The provider will use the overridden loadConfigSources method,
        // which returns the list defined above.
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("dummy-location", testClassLoader, false, expected);
        // WHEN
        List<ConfigSource> actual = provider.getConfigSources(testClassLoader);
        // THEN
        assertEquals(expected, actual, "The provider should return the list supplied during construction");
    }

    @Test
    void getConfigSources_returnsEmptyWhenNoSourcesConfigured() {
        // GIVEN
        List<ConfigSource> expected = List.of();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("empty-location", testClassLoader, false, expected);
        // WHEN
        List<ConfigSource> actual = provider.getConfigSources(testClassLoader);
        // THEN
        assertTrue(actual.isEmpty(), "The provider should return an empty list when no sources are loaded");
    }

    @Test
    void getConfigSources_returnsEmptyList_whenProviderHasNoSources_andClassLoaderIsNull() {
        // GIVEN – provider constructed with an empty stub list
        List<ConfigSource> empty = List.of();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("dummy-location", null, false, empty);
        // WHEN
        List<ConfigSource> result = provider.getConfigSources(null);
        // THEN
        assertTrue(result.isEmpty(), "Expected an empty list when no sources are configured");
    }

    @Test
    void getConfigSources_returnsEmptyList_whenProviderHasNoSources_andClassLoaderIsNonNull() {
        // GIVEN
        List<ConfigSource> empty = List.of();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("dummy-location", testClassLoader, false, empty);
        // WHEN
        List<ConfigSource> result = provider.getConfigSources(testClassLoader);
        // THEN
        assertTrue(result.isEmpty(), "Expected an empty list when no sources are configured");
    }

    @Test
    void getConfigSources_returnsInternalListReference() {
        // GIVEN – provider with an empty list initially
        List<ConfigSource> stub = new ArrayList<>();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("location", testClassLoader, false, stub);
        // WHEN – obtain the list and add two dummy sources
        List<ConfigSource> returned = provider.getConfigSources(testClassLoader);
        ConfigSource cs1 = new DummyConfigSource("source-1", 100);
        ConfigSource cs2 = new DummyConfigSource("source-2", 200);
        returned.add(cs1);
        returned.add(cs2);
        // THEN – the provider's internal list now contains the same instances in order
        List<ConfigSource> internal = provider.getConfigSources(testClassLoader);
        assertSame(returned, internal, "The same mutable list instance should be returned");
        assertEquals(List.of(cs1, cs2), internal, "Internal list must reflect added elements in insertion order");
    }

    @Test
    void getConfigSources_mutatingReturnedListAffectsProviderState() {
        // GIVEN
        List<ConfigSource> stub = new ArrayList<>();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("loc", testClassLoader, false, stub);
        List<ConfigSource> list = provider.getConfigSources(testClassLoader);
        list.add(new DummyConfigSource("tmp", 10));
        // WHEN – clear the list via the returned reference
        list.clear();
        // THEN – provider's internal list is also empty
        assertTrue(provider.getConfigSources(testClassLoader).isEmpty(), "Clearing the returned list must clear the provider's internal state");
    }

    @Test
    void getConfigSources_addingNullThrowsException() {
        // GIVEN
        List<ConfigSource> stub = new ArrayList<>();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("loc", testClassLoader, false, stub);
        List<ConfigSource> list = provider.getConfigSources(testClassLoader);
        // THEN – adding null should behave like a normal ArrayList (NPE)
        assertThrows(NullPointerException.class, () -> list.add(null), "Adding null to the internal list should throw NullPointerException");
    }

    @Test
    void getConfigSources_returnsSameInstance_onSuccessiveCalls_withNullClassLoader() {
        // GIVEN
        List<ConfigSource> stub = new ArrayList<>();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("loc", null, false, stub);
        // WHEN
        List<ConfigSource> first = provider.getConfigSources(null);
        List<ConfigSource> second = provider.getConfigSources(null);
        // THEN
        assertSame(first, second, "Successive calls must return the identical List instance");
    }

    @Test
    void getConfigSources_returnsSameInstance_onSuccessiveCalls_withNonNullClassLoader() {
        // GIVEN
        List<ConfigSource> stub = new ArrayList<>();
        PropertiesConfigSourceProvider provider = new TestablePropertiesConfigSourceProvider("loc", testClassLoader, false, stub);
        // WHEN
        List<ConfigSource> first = provider.getConfigSources(testClassLoader);
        List<ConfigSource> second = provider.getConfigSources(testClassLoader);
        // THEN
        assertSame(first, second, "Successive calls must return the identical List instance");
    }
}