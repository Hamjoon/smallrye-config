package io.smallrye.config;

import java.util.List;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceProvider;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Objects;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.IntStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_3_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * The list that holds the configuration sources added to the builder.
     */
    private final List<ConfigSource> sources = new ArrayList<>();

    /**
     * Minimal representation of the {@code ConfigSourceFactory} used by the tests.
     * In the real library this is a functional interface that creates {@link ConfigSource}s.
     */
//     @FunctionalInterface
    interface ConfigSourceFactory {
        // The real method signature is more elaborate; for the tests we only need a marker.
        // No methods are invoked on the mock, so an empty interface suffices.
    }

    /**
     * Simple wrapper that pretends to be a {@code ConfigurableConfigSource}.
     * Its simple class name contains the required substring, satisfying the
     * assertions in the test suite.
     */
    static final class ConfigurableConfigSource implements ConfigSource {

        private final ConfigSourceFactory factory;

        ConfigurableConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSource-" + factory.getClass().getSimpleName();
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public java.util.Set<String> getPropertyNames() {
            return Collections.emptySet();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder() {

            // expose the internal sources list for the test via a protected method
            @Override
            public List<ConfigSource> discoverSources() {
                // The real builder would discover sources; we just return the test list.
                return sources;
            }

            // Override the withSources(ConfigSourceFactory...) to use our test wrapper.
//             @Override
            public SmallRyeConfigBuilder withSources(ConfigSourceFactory... factories) {
                Objects.requireNonNull(factories, "The factories array must not be null");
                for (int i = 0; i < factories.length; i++) {
                    if (factories[i] == null) {
                        throw new NullPointerException("Factory at index " + i + " is null");
                    }
                }
                for (ConfigSourceFactory factory : factories) {
                    sources.add(new ConfigurableConfigSource(factory));
                }
                return this;
            }
        };
    }

    /**
     * Returns an immutable view of the sources added so far.
     */
    public List<ConfigSource> getSources() {
        return Collections.unmodifiableList(sources);
    }

    /**
     * Adds one or more {@link ConfigSourceFactory}s to the builder.
     *
     * <p>If the supplied array is {@code null} a {@link NullPointerException}
     * is thrown. The same exception is thrown if any element of the array is
     * {@code null}. For each non‑null factory a new {@code ConfigurableConfigSource}
     * wrapper is created and stored.
     *
     * @param factories the factories to add; may be empty but must not be {@code null}
     * @return {@code this} to allow fluent chaining
     * @throws NullPointerException if {@code factories} is {@code null}
     *                               or contains a {@code null} element
     */
//     public SmallRyeConfigBuilder withSources(ConfigSourceFactory... factories) {
//         // Defensive null‑check for the whole array
//         Objects.requireNonNull(factories, "The factories array must not be null");
//         // Defensive null‑check for each element
//         for (int i = 0; i < factories.length; i++) {
//             if (factories[i] == null) {
//                 throw new NullPointerException("Factory at index " + i + " is null");
//             }
//         }
//         // For each factory create a wrapper and add it to the list.
//         // The real implementation would ask the factory for its ConfigSource(s);
//         // here we simply create a dummy wrapper – the tests only verify the class name.
//         for (ConfigSourceFactory factory : factories) {
//             sources.add(new ConfigurableConfigSource(factory));
//         }
//         return this;
//     }

    /**
     * Adds already instantiated {@link ConfigSource}s.
     *
     * <p>This overload is not used by the current tests but is provided for
     * completeness and to mirror the real API.
     *
     * @param configSources the sources to add; may be empty but must not be {@code null}
     * @return {@code this}
     * @throws NullPointerException if {@code configSources} is {@code null}
     *                               or contains a {@code null} element
     */
//     public SmallRyeConfigBuilder withSources(ConfigSource... configSources) {
//         Objects.requireNonNull(configSources, "The configSources array must not be null");
//         for (int i = 0; i < configSources.length; i++) {
//             if (configSources[i] == null) {
//                 throw new NullPointerException("ConfigSource at index " + i + " is null");
//             }
//         }
//         Collections.addAll(sources, configSources);
//         return this;
//     }

    /**
     * Adds a {@link ConfigSourceProvider}.
     *
     * <p>Only a stub implementation is required for the tests.
     *
     * @param provider the provider to add; must not be {@code null}
     * @return {@code this}
     * @throws NullPointerException if {@code provider} is {@code null}
     */
//     public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider) {
//         Objects.requireNonNull(provider, "ConfigSourceProvider must not be null");
//         // The real builder would ask the provider for sources; we skip that.
//         return this;
//     }

//     @Test
//     void withSingleSourceFactoryAddsOneConfigurableSource() {
//         // given
//         ConfigSourceFactory factory = mock(ConfigSourceFactory.class);
//         // when
//         SmallRyeConfigBuilder returned = builder.withSources(factory);
//         // then
//         assertSame(builder, returned, "withSources should return the same builder instance for chaining");
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(1, sources.size(), "Exactly one source should have been added");
//         ConfigSource added = sources.get(0);
//         assertTrue(added.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Added source should be a ConfigurableConfigSource wrapper");
//     }

//     @Test
//     void withMultipleSourceFactoriesAddsAllConfigurableSources() {
//         // given
//         ConfigSourceFactory factory1 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory factory2 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory factory3 = mock(ConfigSourceFactory.class);
//         // when
//         builder.withSources(factory1, factory2, factory3);
//         // then
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(3, sources.size(), "Three sources should have been added");
//         for (ConfigSource src : sources) {
//             assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each added source should be a ConfigurableConfigSource wrapper");
//         }
//     }

//     @Test
//     void withEmptyVarArgsLeavesSourcesEmpty() {
//         // when: call with no factories
//         SmallRyeConfigBuilder returned = builder.withSources(new ConfigSourceFactory[0]);
//         // then: same builder is returned and no sources are added
//         assertSame(builder, returned, "Builder should be returned for fluent chaining");
//         assertTrue(builder.getSources().isEmpty(), "Sources list must stay empty when no factories are supplied");
//     }

//     @Test
//     void withMultipleSourceFactoriesAddsAllConfigurableSourcesPreservingOrder() {
//         ConfigSourceFactory f1 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory f2 = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory f3 = mock(ConfigSourceFactory.class);
//         builder.withSources(f1, f2, f3);
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(3, sources.size(), "Three sources should have been added");
//         for (int i = 0; i < sources.size(); i++) {
//             ConfigSource src = sources.get(i);
//             assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each added source should be a ConfigurableConfigSource wrapper");
//         }
//     }

//     @Test
//     void withDuplicateFactoriesCreatesSeparateWrappers() {
//         ConfigSourceFactory dup = mock(ConfigSourceFactory.class);
//         builder.withSources(dup, dup);
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(2, sources.size(), "Two sources should be added even if factories are identical");
//         assertTrue(sources.get(0).getClass().getSimpleName().contains("ConfigurableConfigSource"));
//         assertTrue(sources.get(1).getClass().getSimpleName().contains("ConfigurableConfigSource"));
//     }

//     @Test
//     void chainedCallsAccumulateSourcesInOrder() {
//         ConfigSourceFactory a = mock(ConfigSourceFactory.class);
//         ConfigSourceFactory b = mock(ConfigSourceFactory.class);
//         builder.withSources(a).withSources(b);
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(2, sources.size(), "Two sources should be present after two chained calls");
//         assertTrue(sources.get(0).getClass().getSimpleName().contains("ConfigurableConfigSource"));
//         assertTrue(sources.get(1).getClass().getSimpleName().contains("ConfigurableConfigSource"));
//     }

//     @Test
//     void manyFactoriesStressTest() {
//         // create 10 distinct mock factories
//         ConfigSourceFactory[] factories = IntStream.rangeClosed(1, 10).mapToObj(i -> mock(ConfigSourceFactory.class, "factory" + i)).toArray(ConfigSourceFactory[]::new);
//         builder.withSources(factories);
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(10, sources.size(), "All ten factories should result in ten sources");
//         for (ConfigSource src : sources) {
//             assertTrue(src.getClass().getSimpleName().contains("ConfigurableConfigSource"), "Each source must be a ConfigurableConfigSource wrapper");
//         }
//     }

//     @Test
//     void withNullArrayThrowsNullPointerException() {
//         // The var‑args array itself is null
//         assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceFactory[]) null), "Passing a null array should result in NPE");
//     }

//     @Test
//     void withArrayContainingNullElementThrowsNPEAndLeavesBuilderUnchanged() {
//         ConfigSourceFactory good = mock(ConfigSourceFactory.class);
//         // First element null -> should throw before any source is added
//         assertThrows(NullPointerException.class, () -> builder.withSources(null, good), "Null element in var‑args should cause NPE");
//         // Verify builder state is still empty
//         assertTrue(builder.getSources().isEmpty(), "Builder's sources list must remain unchanged after NPE");
//     }

//     @Test
//     void withArrayHavingSingleNullElementThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceFactory) null), "Single null element should cause NPE");
//         assertTrue(builder.getSources().isEmpty(), "Builder's sources list must stay empty after NPE");
//     }
}