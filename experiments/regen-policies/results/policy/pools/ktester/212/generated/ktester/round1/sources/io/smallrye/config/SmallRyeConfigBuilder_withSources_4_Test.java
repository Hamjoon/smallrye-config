package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_4_Test {

    private SmallRyeConfigBuilder builder;

    @Mock
    ConfigSourceProvider mockProvider1;

    @Mock
    ConfigSourceProvider mockProvider2;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        builder = null;
    }

    @Test
    void withSourcesAddsProviderToList() {
        // Given: a fresh builder (already set up in @BeforeEach)
        // When: we add a provider
        SmallRyeConfigBuilder returned = builder.withSources(mockProvider1);
        // Then: the builder should return itself (fluent API)
        assertSame(builder, returned, "withSources should return the same builder instance");
        // And: the provider list should contain the added provider
        assertEquals(1, builder.getSourceProviders().size(), "Source providers list should contain exactly one element after one addition");
        assertSame(mockProvider1, builder.getSourceProviders().get(0), "The added provider should be the same instance that was passed");
    }

    @Test
    void withSourcesAccumulatesMultipleProviders() {
        // Given: a builder with one provider already added
        builder.withSources(mockProvider1);
        assertEquals(1, builder.getSourceProviders().size(), "Pre‑condition: list should contain the first provider");
        // When: a second provider is added
        builder.withSources(mockProvider2);
        // Then: both providers should be present in insertion order
        assertEquals(2, builder.getSourceProviders().size(), "Source providers list should contain two elements after adding a second provider");
        assertSame(mockProvider1, builder.getSourceProviders().get(0), "First provider should remain at index 0");
        assertSame(mockProvider2, builder.getSourceProviders().get(1), "Second provider should be added at index 1");
    }

    @Test
    void withSourcesDoesNotModifyOtherBuilderState() {
        // Given: default builder state (no sources, default flags)
        boolean defaultAddDefaultSources = builder.isAddDefaultSources();
        boolean defaultAddSystemSources = builder.isAddSystemSources();
        // When: we add a source provider
        builder.withSources(mockProvider1);
        // Then: unrelated configuration flags must stay unchanged
        assertEquals(defaultAddDefaultSources, builder.isAddDefaultSources(), "Adding a source provider must not change the addDefaultSources flag");
        assertEquals(defaultAddSystemSources, builder.isAddSystemSources(), "Adding a source provider must not change the addSystemSources flag");
    }

    @Test
    void initialStateHasNoSourceProviders() {
        // A newly created builder must start with an empty provider list.
        assertTrue(builder.getSourceProviders().isEmpty(), "A fresh builder should have no source providers");
    }

    @Test
    void addingDuplicateProviderDoesNotDeduplicate() {
        ConfigSourceProvider duplicate = mock(ConfigSourceProvider.class);
        builder.withSources(duplicate);
        builder.withSources(duplicate);
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(2, list.size(), "Both duplicate entries should be stored");
        assertSame(duplicate, list.get(0));
        assertSame(duplicate, list.get(1));
    }

    @Test
    void addingNullProviderIsAllowed() {
        // The method does not guard against null – it should be added as‑is.
        builder.withSources((ConfigSourceProvider) null);
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(1, list.size(), "Null provider should be stored");
        assertNull(list.get(0), "The stored element must be null");
    }

    @Test
    void fluentInterfaceReturnsSameInstanceOnEachCall() {
        SmallRyeConfigBuilder returned1 = builder.withSources(mockProvider1);
        SmallRyeConfigBuilder returned2 = builder.withSources(mockProvider2);
        SmallRyeConfigBuilder returned3 = builder.withSources((ConfigSourceProvider) null);
        assertAll(() -> assertSame(builder, returned1, "First call must return the same instance"), () -> assertSame(builder, returned2, "Second call must return the same instance"), () -> assertSame(builder, returned3, "Third call must return the same instance"));
    }

    @Test
    void addingProvidersDoesNotPopulateConfigSourceList() {
        // Providers are only materialised later; getSources() must stay empty.
        builder.withSources(mockProvider1);
        builder.withSources(mockProvider2);
        assertEquals(2, builder.getSourceProviders().size(), "Provider list should contain two entries");
        assertTrue(builder.getSources().isEmpty(), "ConfigSource list must remain empty before build()");
    }

    @Test
    void builderIdentityRemainsConstantDuringChainedCalls() {
        SmallRyeConfigBuilder b = builder.withSources(mockProvider1).withSources(// reuse mockProvider2 to keep it simple
        mockProvider2).withSources(mockProvider2);
        assertSame(builder, b, "Chained calls must keep returning the original builder");
        assertEquals(3, builder.getSourceProviders().size(), "All three providers should be recorded");
    }

    @Test
    void defaultValuesRemainUnchangedAfterAddingProviders() {
        // Arrange: set a default value first
        builder.withDefaultValue("app.name", "demo");
        Map<String, String> defaultsBefore = builder.getDefaultValues();
        // Act: add two providers
        builder.withSources(mockProvider1);
        builder.withSources(mockProvider2);
        // Assert: default values map is untouched
        Map<String, String> defaultsAfter = builder.getDefaultValues();
        assertEquals(defaultsBefore, defaultsAfter, "Default values map must not be altered by withSources");
        assertEquals("demo", defaultsAfter.get("app.name"));
    }

//     @Test
//     void convertersRegistryIsUnaffectedByAddingProviders() {
//         // Arrange: register a simple String converter
//         Converter<String> upperCaseConverter = s -> s == null ? null : s.toUpperCase();
//         builder.withConverter(String.class, 0, upperCaseConverter);
//         // The builder exposes its converters as a Map<Type, Converter<?>>.
//         // The actual return type is Map<Type, ConverterWithPriority>, which
//         // is a subtype of Converter<?>, so we capture it with a wildcard.
//         Map<java.lang.reflect.Type, ? extends Converter<?>> convertersBefore = builder.getConverters();
//         // Act: add a provider
//         builder.withSources(mockProvider1);
//         // Assert: the converter map is unchanged
//         Map<java.lang.reflect.Type, ? extends Converter<?>> convertersAfter = builder.getConverters();
//         assertEquals(convertersBefore, convertersAfter, "Converter registry must stay the same after adding a source provider");
//         assertTrue(convertersAfter.containsKey(String.class), "String converter must still be present");
//     }

    @Test
    void lambdaProviderIsHandledLikeAnyOtherProvider() {
        // Create a provider via lambda that returns an empty list of ConfigSource
        ConfigSourceProvider lambdaProvider = (classLoader) -> Collections.emptyList();
        builder.withSources(lambdaProvider);
        List<ConfigSourceProvider> list = builder.getSourceProviders();
        assertEquals(1, list.size(), "Lambda provider should be stored");
        assertSame(lambdaProvider, list.get(0), "Stored instance must be the lambda provider");
    }

    @Test
    void addingProviderAfterBuildThrowsIllegalStateException() {
        // Build the configuration – after this the builder should be immutable.
        SmallRyeConfig config = builder.build();
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> builder.withSources(mockProvider1), "Calling withSources after build() must throw IllegalStateException");
        assertTrue(ise.getMessage().toLowerCase().contains("cannot add sources after build"), "Exception message should indicate that sources cannot be added after build");
    }
}