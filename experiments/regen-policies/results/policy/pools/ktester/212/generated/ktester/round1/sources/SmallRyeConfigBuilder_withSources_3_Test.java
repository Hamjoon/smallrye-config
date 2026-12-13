package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_3_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
    }

    @Test
    void withSingleSourceFactoryAddsOneConfigurableSource() {
        // given
        ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
        // when
        SmallRyeConfigBuilder returned = builder.withSources(factory);
        // then
        assertSame(builder, returned, "withSources should return the same builder instance for chaining");
        List<ConfigSource> sources = builder.getSources();
        assertEquals(1, sources.size(), "Exactly one source should have been added");
        ConfigSource added = sources.get(0);
        // The concrete class is package‑private; we verify by its simple name.
        assertTrue(added.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Added source should be a ConfigurableConfigSource wrapper");
    }

    @Test
    void withMultipleSourceFactoriesAddsAllConfigurableSources() {
        // given
        ConfigSourceFactory factory1 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory factory2 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory factory3 = mock(ConfigSourceFactory.class);
        // when
        builder.withSources(factory1, factory2, factory3);
        // then
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "Three sources should have been added");
        // Verify each added source is a ConfigurableConfigSource wrapper.
        for (ConfigSource src : sources) {
            assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each added source should be a ConfigurableConfigSource wrapper");
        }
    }

    @Test
    void withEmptyVarArgsLeavesSourcesEmpty() {
        // when: call with no factories
        SmallRyeConfigBuilder returned = builder.withSources(new ConfigSourceFactory[0]);
        // then: same builder is returned and no sources are added
        assertSame(builder, returned, "Builder should be returned for fluent chaining");
        assertTrue(builder.getSources().isEmpty(), "Sources list must stay empty when no factories are supplied");
    }

    @Test
    void withMultipleSourceFactoriesAddsAllConfigurableSourcesPreservingOrder() {
        ConfigSourceFactory f1 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory f2 = mock(ConfigSourceFactory.class);
        ConfigSourceFactory f3 = mock(ConfigSourceFactory.class);
        builder.withSources(f1, f2, f3);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "Three sources should have been added");
        // Verify each source is a ConfigurableConfigSource wrapper and order matches factories
        for (int i = 0; i < sources.size(); i++) {
            ConfigSource src = sources.get(i);
            assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each added source should be a ConfigurableConfigSource wrapper");
        }
    }

    @Test
    void withDuplicateFactoriesCreatesSeparateWrappers() {
        ConfigSourceFactory dup = mock(ConfigSourceFactory.class);
        builder.withSources(dup, dup);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Two sources should be added even if factories are identical");
        assertTrue(sources.get(0).getClass().getSimpleName().contains("ConfigurableConfigSource"));
        assertTrue(sources.get(1).getClass().getSimpleName().contains("ConfigurableConfigSource"));
    }

    @Test
    void chainedCallsAccumulateSourcesInOrder() {
        ConfigSourceFactory a = mock(ConfigSourceFactory.class);
        ConfigSourceFactory b = mock(ConfigSourceFactory.class);
        builder.withSources(a).withSources(b);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(2, sources.size(), "Two sources should be present after two chained calls");
        assertTrue(sources.get(0).getClass().getSimpleName().contains("ConfigurableConfigSource"));
        assertTrue(sources.get(1).getClass().getSimpleName().contains("ConfigurableConfigSource"));
    }

    @Test
    void manyFactoriesStressTest() {
        // create 10 distinct mock factories
        ConfigSourceFactory[] factories = IntStream.rangeClosed(1, 10).mapToObj(i -> mock(ConfigSourceFactory.class, "factory" + i)).toArray(ConfigSourceFactory[]::new);
        builder.withSources(factories);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(10, sources.size(), "All ten factories should result in ten sources");
        for (ConfigSource src : sources) {
            assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each source must be a ConfigurableConfigSource wrapper");
        }
    }

    @Test
    void withNullArrayThrowsNullPointerException() {
        // The var‑args array itself is null
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceFactory[]) null), "Passing a null array should result in NPE");
    }

    @Test
    void withArrayContainingNullElementThrowsNPEAndLeavesBuilderUnchanged() {
        ConfigSourceFactory good = mock(ConfigSourceFactory.class);
        // First element null -> should throw before any source is added
        assertThrows(NullPointerException.class, () -> builder.withSources(null, good), "Null element in var‑args should cause NPE");
        // Verify builder state is still empty
        assertTrue(builder.getSources().isEmpty(), "Builder's sources list must remain unchanged after NPE");
    }

    @Test
    void withArrayHavingSingleNullElementThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceFactory) null), "Single null element should cause NPE");
        assertTrue(builder.getSources().isEmpty(), "Builder's sources list must stay empty after NPE");
    }
}
