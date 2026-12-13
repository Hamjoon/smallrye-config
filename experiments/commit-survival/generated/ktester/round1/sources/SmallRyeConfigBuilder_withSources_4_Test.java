package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_4_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh builder instance
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void withSourcesAddsProviderToList_andReturnsSameBuilder() {
        // given
        ConfigSourceProvider provider = mock(ConfigSourceProvider.class);
        List<ConfigSourceProvider> before = builder.getSourceProviders();
        assertTrue(before.isEmpty(), "sourceProviders list should be empty before adding");
        // when
        SmallRyeConfigBuilder returned = builder.withSources(provider);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance for chaining");
        List<ConfigSourceProvider> after = builder.getSourceProviders();
        assertEquals(1, after.size(), "sourceProviders list should contain exactly one element after adding");
        assertSame(provider, after.get(0), "The added provider should be the same instance that was passed");
    }

    @Test
    void withSourcesCanBeCalledMultipleTimes_andAccumulatesProviders() {
        // given
        ConfigSourceProvider provider1 = mock(ConfigSourceProvider.class);
        ConfigSourceProvider provider2 = mock(ConfigSourceProvider.class);
        // when
        builder.withSources(provider1).withSources(provider2);
        // then
        List<ConfigSourceProvider> providers = builder.getSourceProviders();
        assertEquals(2, providers.size(), "Two providers should have been added");
        assertSame(provider1, providers.get(0), "First provider should be at index 0");
        assertSame(provider2, providers.get(1), "Second provider should be at index 1");
    }

    /**
     * 1. Basic functionality – null provider **
     */
    @Test
    void withSourcesAcceptsNullProvider() {
        // given
        ConfigSourceProvider nullProvider = null;
        // when
        SmallRyeConfigBuilder returned = builder.withSources(nullProvider);
        // then
        assertSame(builder, returned, "Method must return the same builder instance");
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(1, list.size(), "List size should be 1 after adding null");
        assertNull(list.get(0), "The stored element must be null");
    }

    /**
     * 2. Duplicate provider handling **
     */
    @Test
    void withSourcesAllowsDuplicateProviders() {
        // given
        ConfigSourceProvider mockProvider = mock(ConfigSourceProvider.class);
        // when
        builder.withSources(mockProvider).withSources(mockProvider);
        // then
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(2, list.size(), "Both duplicate entries should be stored");
        assertSame(mockProvider, list.get(0), "First occurrence should be the same instance");
        assertSame(mockProvider, list.get(1), "Second occurrence should be the same instance");
    }

    /**
     * 3. Cumulative order across multiple calls **
     */
    @Test
    void withSourcesPreservesCumulativeInsertionOrder() {
        // given three distinct providers
        ConfigSourceProvider a = mock(ConfigSourceProvider.class);
        ConfigSourceProvider b = mock(ConfigSourceProvider.class);
        ConfigSourceProvider c = mock(ConfigSourceProvider.class);
        // when
        builder.withSources(a);
        builder.withSources(b);
        builder.withSources(c);
        // then
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(List.of(a, b, c), list, "Insertion order must be preserved across calls");
    }

    /**
     * 4. Mixed null and non‑null entries **
     */
    @Test
    void withSourcesHandlesMixedNullAndNonNullProviders() {
        // given
        ConfigSourceProvider valid = mock(ConfigSourceProvider.class);
        ConfigSourceProvider nullProvider = null;
        // when
        builder.withSources(nullProvider).withSources(valid).withSources(nullProvider);
        // then
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(3, list.size(), "List should contain three entries");
        assertNull(list.get(0), "First entry should be null");
        assertSame(valid, list.get(1), "Second entry should be the valid provider");
        assertNull(list.get(2), "Third entry should be null");
    }

    /**
     * 5. Builder instance isolation **
     */
    @Test
    void eachBuilderHasItsOwnIndependentSourceProviderList() {
        // builder1
        SmallRyeConfigBuilder builder1 = new SmallRyeConfigBuilder();
        ConfigSourceProvider providerX = mock(ConfigSourceProvider.class);
        builder1.withSources(providerX);
        List<ConfigSourceProvider> list1 = builder1.getSourceProviders();
        assertEquals(1, list1.size(), "builder1 should have exactly one provider");
        assertSame(providerX, list1.get(0), "builder1 should contain its own provider");
        // builder2 (new instance)
        SmallRyeConfigBuilder builder2 = new SmallRyeConfigBuilder();
        ConfigSourceProvider providerY = mock(ConfigSourceProvider.class);
        builder2.withSources(providerY);
        List<ConfigSourceProvider> list2 = builder2.getSourceProviders();
        assertEquals(1, list2.size(), "builder2 should have exactly one provider");
        assertSame(providerY, list2.get(0), "builder2 should contain its own provider");
        // ensure no cross‑contamination
        assertNotSame(list1, list2, "The internal lists must be different objects");
        assertNotEquals(list1, list2, "The contents must be different");
    }

    /**
     * 6. Lambda provider handling **
     */
    @Test
    void withSourcesAcceptsLambdaProvider() {
        // given a lambda that implements ConfigSourceProvider
        ConfigSourceProvider lambdaProvider = (classLoader) -> Collections.emptyList();
        // when
        SmallRyeConfigBuilder returned = builder.withSources(lambdaProvider);
        // then
        assertSame(builder, returned, "Method must return the same builder instance");
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(1, list.size(), "List size should be 1 after adding lambda provider");
        assertSame(lambdaProvider, list.get(0), "Stored provider must be the same lambda instance");
    }
}
