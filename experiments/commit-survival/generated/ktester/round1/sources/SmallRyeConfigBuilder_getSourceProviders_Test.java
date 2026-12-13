package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getSourceProviders_Test {

    private SmallRyeConfigBuilder builder;

    /* Helper dummy implementation – the real behaviour of a provider is not
     * needed for these tests; we only need distinct instances. */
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
            return "DummyConfigSourceProvider{" + "name='" + name + '\'' + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void getSourceProviders_initiallyEmpty() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertNotNull(providers, "The source providers list should never be null");
        assertTrue(providers.isEmpty(), "A newly created builder should have no source providers");
    }

    @Test
    void getSourceProviders_reflectsAddedProviderViaWithSources(@Mock ConfigSourceProvider mockProvider) {
        // Add a provider using the public API
        builder.withSources(mockProvider);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "Exactly one provider should have been added");
        assertSame(mockProvider, providers.get(0), "The added provider should be the same instance as the mock");
    }

    @Test
    void getSourceProviders_returnsLiveList() {
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        // Manipulate the returned list directly
        ConfigSourceProvider dummy = mock(ConfigSourceProvider.class);
        providers.add(dummy);
        // The builder should see the same change because the list is live
        assertEquals(1, builder.getSourceProviders().size(), "The builder's list should reflect modifications made to the returned list");
        assertSame(dummy, builder.getSourceProviders().get(0), "The element added to the returned list should be present in the builder's internal list");
    }

    @Test
    void getSourceProviders_multipleAdditionsPreserveOrder() {
        DummyConfigSourceProvider provider1 = new DummyConfigSourceProvider("first");
        DummyConfigSourceProvider provider2 = new DummyConfigSourceProvider("second");
        builder.withSources(provider1);
        builder.withSources(provider2);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(2, providers.size(), "Two providers should have been added");
        assertSame(provider1, providers.get(0), "First added provider must be at index 0");
        assertSame(provider2, providers.get(1), "Second added provider must be at index 1");
    }

    @Test
    void getSourceProviders_nullProviderThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceProvider) null), "Calling withSources(null) should throw NullPointerException");
    }

    @Test
    void getSourceProviders_sameReferenceAcrossCalls() {
        List<ConfigSourceProvider> firstCall = builder.getSourceProviders();
        List<ConfigSourceProvider> secondCall = builder.getSourceProviders();
        assertSame(firstCall, secondCall, "Successive calls to getSourceProviders() must return the identical list instance");
    }

    @Test
    void getSourceProviders_clearingReturnedListEmptiesBuilder() {
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider();
        builder.withSources(provider);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "Provider should be present before clearing");
        providers.clear();
        assertTrue(builder.getSourceProviders().isEmpty(), "After clearing the returned list, the builder's internal list must be empty");
    }

    @Test
    void getSourceProviders_removeElementViaReturnedList() {
        DummyConfigSourceProvider provider = new DummyConfigSourceProvider();
        builder.withSources(provider);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(1, providers.size(), "Provider should be present before removal");
        providers.remove(0);
        assertTrue(builder.getSourceProviders().isEmpty(), "Removing an element from the returned list must also remove it from the builder");
    }

    @Test
    void getSourceProviders_addDirectlyToReturnedList() {
        DummyConfigSourceProvider provider1 = new DummyConfigSourceProvider("first");
        DummyConfigSourceProvider provider2 = new DummyConfigSourceProvider("second");
        builder.withSources(provider1);
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        // Directly add a second provider via the live list
        providers.add(provider2);
        assertEquals(2, builder.getSourceProviders().size(), "Adding directly to the returned list must affect the builder's internal collection");
        assertSame(provider2, builder.getSourceProviders().get(1), "The second element must be the provider added directly");
    }

    @Test
    void getSourceProviders_laterAdditionIsVisibleInPreviouslyObtainedList() {
        DummyConfigSourceProvider initial = new DummyConfigSourceProvider("initial");
        DummyConfigSourceProvider later = new DummyConfigSourceProvider("later");
        builder.withSources(initial);
        List<ConfigSourceProvider> obtainedList = builder.getSourceProviders();
        assertEquals(1, obtainedList.size(), "Initially the list should contain only the first provider");
        // Add another provider via the builder API after the list has been retrieved
        builder.withSources(later);
        assertEquals(2, obtainedList.size(), "The previously obtained list must reflect the later addition");
        assertSame(later, obtainedList.get(1), "The second element of the list must be the later added provider");
    }
}
