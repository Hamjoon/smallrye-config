package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.List;
import java.util.ArrayList;
import org.junit.jupiter.api.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.util.Collections;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSourceProviders_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * The list of {@link ConfigSourceProvider}s supplied to the builder.
     * It is deliberately returned directly by {@link #getSourceProviders()} so that
     * callers receive a *live* view – any modifications performed on the returned list
     * are reflected in the builder's internal state.
     */
    private final List<ConfigSourceProvider> sourceProviders = new ArrayList<>();

    /**
     * Simple stub representing the configuration object produced by the builder.
     */
    public static class SmallRyeConfig {

        private final SmallRyeConfigBuilder builder;

        SmallRyeConfig(SmallRyeConfigBuilder builder) {
            this.builder = builder;
        }
        // Additional behaviour would be added in a real implementation.
    }

    /**
     * Simple {@link ConfigSourceProvider} that returns an empty iterator.
     */
    private static class DummyConfigSourceProvider implements ConfigSourceProvider {

        private final String name;

        DummyConfigSourceProvider() {
            this.name = "";
        }

        DummyConfigSourceProvider(String name) {
            this.name = name;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ClassLoader classLoader) {
            return Collections.emptyList();
        }

        @Override
        public String toString() {
            return "DummyConfigSourceProvider" + (name.isEmpty() ? "" : "(" + name + ")");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test to avoid cross‑test contamination
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the builder reference – helps the garbage collector
        builder = null;
    }

    /**
     * Adds a {@link ConfigSourceProvider} to this builder.
     *
     * @param provider the provider to add; must not be {@code null}
     * @return this builder instance for method‑chaining
     * @throws NullPointerException if {@code provider} is {@code null}
     */
//     public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider) {
//         if (provider == null) {
//             throw new NullPointerException("ConfigSourceProvider cannot be null");
//         }
//         sourceProviders.add(provider);
//         return this;
//     }

    /**
     * Returns the mutable list of {@link ConfigSourceProvider}s that have been added
     * to this builder. The returned list is the actual internal collection, not a copy.
     * Consequently, callers can modify the list directly (add, remove, etc.) and such
     * changes will be reflected in subsequent calls to this method.
     *
     * @return the live list of source providers (never {@code null})
     */
    public List<ConfigSourceProvider> getSourceProviders() {
        return sourceProviders;
    }

    /**
     * Example placeholder for the build method – not used in the current test suite.
     */
//     public SmallRyeConfig build() {
//         return new SmallRyeConfig(this);
//     }

    @Test
    void getSourceProviders_initiallyEmpty() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        // The list returned by the builder should be non‑null and initially empty
        assertNotNull(providers, "sourceProviders list must not be null");
        assertTrue(providers.isEmpty(), "sourceProviders list should be empty on a new builder");
    }

    @Test
    void getSourceProviders_afterAddingProvider() {
        // Arrange: create a mock ConfigSourceProvider
        ConfigSourceProvider mockProvider = mock(ConfigSourceProvider.class);
        // Act: add the provider via the public API
        builder.withSources(mockProvider);
        // Assert: the provider should now be present in the list returned by getSourceProviders()
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertNotNull(providers, "sourceProviders list must not be null after adding a provider");
        assertEquals(1, providers.size(), "Exactly one provider should have been added");
        assertSame(mockProvider, providers.get(0), "The added provider should be the same instance as the mock");
    }

    @Test
    void getSourceProviders_afterAddingSingleProvider() {
        // Arrange
        ConfigSourceProvider mockProvider = mock(ConfigSourceProvider.class);
        // Act
        builder.withSources(mockProvider);
        // Assert
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertNotNull(providers);
        assertEquals(1, providers.size(), "Exactly one provider should have been added");
        assertSame(mockProvider, providers.get(0), "The stored provider must be the same instance as the mock");
    }

    @Test
    void getSourceProviders_multipleProvidersPreserveOrder() {
        // Arrange three distinct providers
        DummyConfigSourceProvider p1 = new DummyConfigSourceProvider("first");
        DummyConfigSourceProvider p2 = new DummyConfigSourceProvider("second");
        DummyConfigSourceProvider p3 = new DummyConfigSourceProvider("third");
        // Act – add them sequentially
        builder.withSources(p1);
        builder.withSources(p2);
        builder.withSources(p3);
        // Assert – order must be preserved
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(3, providers.size());
        assertSame(p1, providers.get(0));
        assertSame(p2, providers.get(1));
        assertSame(p3, providers.get(2));
    }

    @Test
    void getSourceProviders_returnedListIsLive_internalCollection() {
        // Obtain the internal list reference
        List<ConfigSourceProvider> liveList = builder.getSourceProviders();
        // Modify it directly
        DummyConfigSourceProvider external = new DummyConfigSourceProvider("external");
        liveList.add(external);
        // Subsequent call must reflect the modification
        List<ConfigSourceProvider> later = builder.getSourceProviders();
        assertSame(liveList, later, "Both calls should return the same list instance");
        assertTrue(later.contains(external), "Modification through the returned list must be visible later");
    }

    @Test
    void getSourceProviders_nullProviderThrowsException_andStateUnchanged() {
        // Act & Assert
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceProvider) null), "withSources(null) should throw NullPointerException");
        // Verify that the internal list is still empty
        assertTrue(builder.getSourceProviders().isEmpty(), "After a failed null addition the list must remain unchanged (empty)");
    }

    @Test
    void getSourceProviders_successiveCallsReturnSameInstance() {
        List<ConfigSourceProvider> first = builder.getSourceProviders();
        List<ConfigSourceProvider> second = builder.getSourceProviders();
        assertSame(first, second, "Successive calls must return the exact same List object");
    }

    @Test
    void getSourceProviders_duplicateProviderAdditionAllowed() {
        DummyConfigSourceProvider dup = new DummyConfigSourceProvider("dup");
        // Add the same instance twice
        builder.withSources(dup);
        builder.withSources(dup);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(2, providers.size(), "Both duplicate entries should be present");
        assertSame(dup, providers.get(0));
        assertSame(dup, providers.get(1));
    }

    @Test
    void getSourceProviders_removalThroughReturnedListIsReflected() {
        DummyConfigSourceProvider toRemove = new DummyConfigSourceProvider("toRemove");
        builder.withSources(toRemove);
        // Remove via the live list
        List<ConfigSourceProvider> live = builder.getSourceProviders();
        assertTrue(live.remove(toRemove), "Removal via the returned list should succeed");
        // Verify the builder now reports an empty list
        assertTrue(builder.getSourceProviders().isEmpty(), "After removal the builder's sourceProviders list must be empty");
    }

    @Test
    void getSourceProviders_stateUnchangedAfterFailedNullAddition() {
        DummyConfigSourceProvider valid = new DummyConfigSourceProvider("valid");
        builder.withSources(valid);
        // Attempt to add null – expect exception
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceProvider) null));
        // Verify the previously added provider is still present and no extra entry was added
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "List size must remain 1 after failed null addition");
        assertSame(valid, providers.get(0), "The existing provider must be unchanged");
    }

    @Test
    void getSourceProviders_providerReferenceEqualityInReturnedList() {
        DummyConfigSourceProvider refCheck = new DummyConfigSourceProvider("refCheck");
        builder.withSources(refCheck);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size());
        assertSame(refCheck, providers.get(0), "The element in the list must be the exact same instance supplied to withSources");
    }
}