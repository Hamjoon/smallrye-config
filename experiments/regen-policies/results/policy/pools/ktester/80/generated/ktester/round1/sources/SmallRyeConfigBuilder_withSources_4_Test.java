package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_4_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceProvider mockProvider;

    /**
     * Minimal {@link ConfigSourceProvider} implementation that carries a name.
     * It returns an empty {@link java.lang.Iterable} for {@code getConfigSources},
     * which is sufficient for the builder tests.
     */
    private static class MockConfigSourceProvider implements ConfigSourceProvider {

        private final String name;

        MockConfigSourceProvider(String name) {
            this.name = name;
        }

        @Override
        public Iterable<org.eclipse.microprofile.config.spi.ConfigSource> getConfigSources(ClassLoader classLoader) {
            // Return an empty iterable – the actual ConfigSource instances are irrelevant for these tests.
            return Collections.emptyList();
        }

        @Override
        public String toString() {
            return "MockConfigSourceProvider{" + name + '}';
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder before each test.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Calls {@link SmallRyeConfigBuilder#withSources(ConfigSourceProvider)} for each element
     * of {@code providers} in order, returning the builder (the same instance each time).
     */
    private static SmallRyeConfigBuilder applyProviders(SmallRyeConfigBuilder builder, List<ConfigSourceProvider> providers) {
        for (ConfigSourceProvider p : providers) {
            builder.withSources(p);
        }
        return builder;
    }

    private static Stream<Arguments> basicFunctionalityProvider() {
        MockConfigSourceProvider p1 = new MockConfigSourceProvider("provider1");
        MockConfigSourceProvider pA = new MockConfigSourceProvider("providerA");
        MockConfigSourceProvider pB = new MockConfigSourceProvider("providerB");
        return Stream.of(// single non‑null provider
        Arguments.of("Adds a single non‑null ConfigSourceProvider", List.of(p1), List.of(p1)), // single null provider
        Arguments.of("Adds a null ConfigSourceProvider (should be stored as null)", List.of((ConfigSourceProvider) null), List.of((Object) null)), // two non‑null providers
        Arguments.of("Adds two different providers in order", List.of(pA, pB), List.of(pA, pB)));
    }

    private static Stream<Arguments> duplicateNullProvider() {
        return Stream.of(Arguments.of("Adds null twice, preserving both entries", List.of((ConfigSourceProvider) null, (ConfigSourceProvider) null), List.of((Object) null, (Object) null)));
    }

    private static Stream<Arguments> duplicateProviderInstances() {
        MockConfigSourceProvider dup = new MockConfigSourceProvider("dupProvider");
        return Stream.of(Arguments.of("Adds the same provider instance twice", List.of(dup, dup), List.of(dup, dup)));
    }

    private static Stream<Arguments> mixedNullAndNonNullProvider() {
        MockConfigSourceProvider first = new MockConfigSourceProvider("first");
        MockConfigSourceProvider second = new MockConfigSourceProvider("second");
        return Stream.of(Arguments.of("Mixed sequence: non‑null, null, non‑null", List.of(first, null, second), List.of(first, null, second)));
    }

    @Test
    void withSourcesAddsProviderToList() {
        // Given: a fresh builder and a mocked ConfigSourceProvider (already injected by Mockito).
        // When: we call withSources with the mock provider.
        SmallRyeConfigBuilder returned = builder.withSources(mockProvider);
        // Then: the returned builder should be the same instance (fluent API).
        assertSame(builder, returned, "withSources should return the same builder instance");
        // And: the internal sourceProviders list should contain the mock provider exactly once.
        assertNotNull(builder.getSourceProviders(), "sourceProviders list should not be null");
        assertEquals(1, builder.getSourceProviders().size(), "sourceProviders list should contain exactly one element after withSources");
        assertSame(mockProvider, builder.getSourceProviders().get(0), "The provider stored in sourceProviders should be the mockProvider");
    }

    @Test
    void withSourcesCanBeCalledMultipleTimes() {
        // Given: two distinct mocked providers.
        ConfigSourceProvider provider1 = mock(ConfigSourceProvider.class);
        ConfigSourceProvider provider2 = mock(ConfigSourceProvider.class);
        // When: we add both providers sequentially.
        builder.withSources(provider1).withSources(provider2);
        // Then: both providers should be present in insertion order.
        assertEquals(2, builder.getSourceProviders().size(), "sourceProviders list should contain two elements after two calls");
        assertSame(provider1, builder.getSourceProviders().get(0), "First provider should be provider1");
        assertSame(provider2, builder.getSourceProviders().get(1), "Second provider should be provider2");
    }

    @Test
    void initialEmptyState() {
        // Verify that a newly created builder has an empty sourceProviders list.
        assertNotNull(builder.getSourceProviders(), "sourceProviders list should be non‑null");
        assertTrue(builder.getSourceProviders().isEmpty(), "sourceProviders list should be empty before any withSources call");
    }

    /**
     * Basic functionality: single non‑null, single null, and two providers.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("basicFunctionalityProvider")
    void withSourcesBasicFunctionality(String description, List<ConfigSourceProvider> inputProviders, List<Object> expectedContents) {
        // When: apply the providers
        SmallRyeConfigBuilder returned = applyProviders(builder, inputProviders);
        // Then: fluent API contract
        assertSame(builder, returned, "withSources should return the same builder instance");
        // Verify internal list size and order
        List<ConfigSourceProvider> actual = builder.getSourceProviders();
        assertEquals(expectedContents.size(), actual.size(), "sourceProviders list size should match expected");
        for (int i = 0; i < expectedContents.size(); i++) {
            Object expected = expectedContents.get(i);
            ConfigSourceProvider actualProvider = actual.get(i);
            if (expected == null) {
                assertNull(actualProvider, "Element at index " + i + " should be null");
            } else {
                assertSame(expected, actualProvider, "Element at index " + i + " should be the same instance as expected");
            }
        }
    }

    /**
     * Duplicate null entries test.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("duplicateNullProvider")
    void withSourcesDuplicateNulls(String description, List<ConfigSourceProvider> inputProviders, List<Object> expectedContents) {
        applyProviders(builder, inputProviders);
        List<ConfigSourceProvider> actual = builder.getSourceProviders();
        assertEquals(expectedContents.size(), actual.size(), "sourceProviders list size should match expected for duplicate nulls");
        for (int i = 0; i < expectedContents.size(); i++) {
            assertNull(actual.get(i), "Element at index " + i + " should be null");
        }
    }

    /**
     * Duplicate provider instances test.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("duplicateProviderInstances")
    void withSourcesDuplicateProviderInstances(String description, List<ConfigSourceProvider> inputProviders, List<Object> expectedContents) {
        applyProviders(builder, inputProviders);
        List<ConfigSourceProvider> actual = builder.getSourceProviders();
        assertEquals(expectedContents.size(), actual.size(), "sourceProviders list size should match expected for duplicate instances");
        for (int i = 0; i < expectedContents.size(); i++) {
            assertSame(expectedContents.get(i), actual.get(i), "Element at index " + i + " should be the same instance as expected");
        }
    }

    /**
     * Mixed null and non‑null providers test.
     */
    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("mixedNullAndNonNullProvider")
    void withSourcesMixedNullAndNonNull(String description, List<ConfigSourceProvider> inputProviders, List<Object> expectedContents) {
        applyProviders(builder, inputProviders);
        List<ConfigSourceProvider> actual = builder.getSourceProviders();
        assertEquals(expectedContents.size(), actual.size(), "sourceProviders list size should match expected for mixed input");
        for (int i = 0; i < expectedContents.size(); i++) {
            Object expected = expectedContents.get(i);
            ConfigSourceProvider actualProvider = actual.get(i);
            if (expected == null) {
                assertNull(actualProvider, "Element at index " + i + " should be null");
            } else {
                assertSame(expected, actualProvider, "Element at index " + i + " should be the same instance as expected");
            }
        }
    }
}
