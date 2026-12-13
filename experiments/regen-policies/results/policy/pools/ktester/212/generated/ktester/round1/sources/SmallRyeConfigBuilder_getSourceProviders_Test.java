package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.ArrayList;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSourceProviders_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceProvider mockProvider1;

    @Mock
    ConfigSourceProvider mockProvider2;

    /**
     * Minimal {@link ConfigSourceProvider} used for testing. It returns an empty
     * list of {@link ConfigSource} because the actual sources are irrelevant for
     * the {@code getSourceProviders()} contract.
     */
    private static class DummyConfigSourceProvider implements ConfigSourceProvider {

        private final String name;

        DummyConfigSourceProvider(String name) {
            this.name = name;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            // No real config sources needed for these tests.
            return List.of();
        }

        @Override
        public String toString() {
            return "DummyConfigSourceProvider{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getSourceProviders_ShouldBeEmptyInitially() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertNotNull(providers, "The returned list must never be null");
        assertTrue(providers.isEmpty(), "The source providers list should be empty for a fresh builder");
    }

    @Test
    void getSourceProviders_ShouldContainAddedProvider() {
        // Add a provider using the public API.
        builder.withSources(mockProvider1);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "Exactly one provider should have been added");
        assertSame(mockProvider1, providers.get(0), "The provider in the list should be the one that was added");
    }

    @Test
    void getSourceProviders_ShouldReflectMultipleAdds() {
        builder.withSources(mockProvider1).withSources(mockProvider2);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(2, providers.size(), "Two providers should be present after adding two");
        assertTrue(providers.contains(mockProvider1), "First provider should be present");
        assertTrue(providers.contains(mockProvider2), "Second provider should be present");
    }

    @Test
    void getSourceProviders_ReturnedListIsMutable() {
        // Directly modify the list returned by the getter.
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        // mutate the list
        providers.add(mockProvider1);
        // The builder should now see the added provider because it returns the same list instance.
        List<ConfigSourceProvider> providersFromBuilder = builder.getSourceProviders();
        assertEquals(1, providersFromBuilder.size(), "Mutating the returned list should affect the builder's state");
        assertSame(mockProvider1, providersFromBuilder.get(0), "The mutated element should be the mock provider");
    }

    @Test
    void getSourceProviders_ShouldReturnSameInstanceOnMultipleCalls() {
        List<ConfigSourceProvider> firstCall = builder.getSourceProviders();
        List<ConfigSourceProvider> secondCall = builder.getSourceProviders();
        assertSame(firstCall, secondCall, "Multiple calls must return the exact same List instance");
    }

    @Test
    void getSourceProviders_ShouldAllowNullElements() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        // add a null entry directly
        providers.add(null);
        assertEquals(1, providers.size(), "List should contain the null element");
        assertNull(providers.get(0), "The stored element must be null");
    }

    @Test
    void getSourceProviders_ShouldPreserveInsertionOrder() {
        DummyConfigSourceProvider providerA = new DummyConfigSourceProvider("A");
        DummyConfigSourceProvider providerB = new DummyConfigSourceProvider("B");
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        providers.add(providerA);
        providers.add(providerB);
        assertEquals(2, providers.size(), "Two providers should have been added");
        assertSame(providerA, providers.get(0), "First inserted provider must be at index 0");
        assertSame(providerB, providers.get(1), "Second inserted provider must be at index 1");
    }

    @Test
    void getSourceProviders_ShouldAllowDuplicateEntries() {
        DummyConfigSourceProvider providerC = new DummyConfigSourceProvider("C");
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        providers.add(providerC);
        // duplicate
        providers.add(providerC);
        assertEquals(2, providers.size(), "Both duplicate entries should be present");
        assertSame(providerC, providers.get(0), "First occurrence should be the same instance");
        assertSame(providerC, providers.get(1), "Second occurrence should also be the same instance");
    }

    @Test
    void getSourceProviders_ShouldAllowRemoval() {
        DummyConfigSourceProvider providerD = new DummyConfigSourceProvider("D");
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        providers.add(providerD);
        assertFalse(providers.isEmpty(), "Provider should be present before removal");
        boolean removed = providers.remove(providerD);
        assertTrue(removed, "remove(Object) should return true for existing element");
        assertTrue(providers.isEmpty(), "List should be empty after removal");
    }

    @Test
    void getSourceProviders_ShouldAllowClearOperation() {
        DummyConfigSourceProvider providerE = new DummyConfigSourceProvider("E");
        DummyConfigSourceProvider providerF = new DummyConfigSourceProvider("F");
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        providers.add(providerE);
        providers.add(providerF);
        assertEquals(2, providers.size(), "Two providers should be present before clear");
        providers.clear();
        assertTrue(providers.isEmpty(), "List should be empty after clear()");
    }

    @Test
    void getSourceProviders_ShouldBeArrayListInstance() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertTrue(providers instanceof ArrayList, "Returned list should be an instance of java.util.ArrayList");
    }

    @Test
    void getSourceProviders_SharedMutableReferenceAfterWithSources() {
        // Obtain the mutable list first.
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        DummyConfigSourceProvider providerH = new DummyConfigSourceProvider("H");
        DummyConfigSourceProvider providerI = new DummyConfigSourceProvider("I");
        // Directly add one provider.
        providers.add(providerH);
        // Add another via the public API.
        builder.withSources(providerI);
        // The same list instance should now contain both providers.
        assertEquals(2, providers.size(), "List should contain both directly added and withSources-added providers");
        assertTrue(providers.contains(providerH), "Directly added provider should be present");
        assertTrue(providers.contains(providerI), "Provider added via withSources should be present");
    }

    @Test
    void getSourceProviders_WithSourcesIntegration() {
        DummyConfigSourceProvider providerG = new DummyConfigSourceProvider("G");
        // Use the builder's withSources method.
        builder.withSources(providerG);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "Provider added via withSources should appear in the list");
        assertSame(providerG, providers.get(0), "The provider instance must match the one supplied");
    }
}
