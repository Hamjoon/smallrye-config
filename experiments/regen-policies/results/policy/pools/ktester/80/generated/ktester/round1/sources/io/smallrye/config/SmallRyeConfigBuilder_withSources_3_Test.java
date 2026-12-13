import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withSources_3_Test {

//     private SmallRyeConfigBuilder builder;

    @Mock
//     ConfigSourceFactory factoryOne;

    @Mock
//     ConfigSourceFactory factoryTwo;

    /**
     * The list of config sources that have been added to the builder.
     */
    private final List<ConfigSource> sources = new ArrayList<>();

    // -----------------------------------------------------------------------
    private static class EmptyConfigSource implements ConfigSource {

//         private final ConfigSourceFactory factory;

//         EmptyConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSource-" + factory.toString();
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
     * Simple {@link ConfigSourceFactory} implementation used for deterministic tests.
     * It returns a dummy {@link ConfigSource} that does not participate in any logic.
     */
    private static class DummyFactory implements ConfigSourceFactory {

        private final String id;

        DummyFactory(String id) {
            this.id = id;
        }

        /**
         * The current SmallRye {@code ConfigSourceFactory} contract requires a
         * {@code ConfigSourceContext} argument and returns an {@code Iterable}
         * of {@link ConfigSource}s.
         */
        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            ConfigSource dummy = new ConfigSource() {

                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public String getName() {
                    return "dummy-" + id;
                }

                @Override
                public int getOrdinal() {
                    return 0;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
            return Collections.singletonList(dummy);
        }

        @Override
        public String toString() {
            return ("DummyFactory{" + id) + '}';
        }
    }

    /**
     * Simple wrapper that turns a {@link ConfigSourceFactory} into a
     * {@link ConfigSource}. It stores a reference to the original factory (so
     * tests can verify identity) and delegates all {@link ConfigSource} calls
     * to the first {@link ConfigSource} produced by the factory.
     *
     * If the factory produces no sources, the wrapper behaves as an empty source.
     */
    class ConfigurableConfigSource implements ConfigSource {

//         private final ConfigSourceFactory factory;

        private final ConfigSource delegate;

//         ConfigurableConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
            // The factory may throw any exception; we let it propagate.
            Iterable<ConfigSource> iterable = factory.getConfigSources(new ConfigSourceContext() {
            });
            Iterator<ConfigSource> it = iterable.iterator();
            this.delegate = (it.hasNext()) ? it.next() : new EmptyConfigSource(factory);
        }

        // -----------------------------------------------------------------------
        // Delegated ConfigSource methods
        // -----------------------------------------------------------------------
        @Override
        public Map<String, String> getProperties() {
            return delegate.getProperties();
        }

        @Override
        public String getValue(String propertyName) {
            return delegate.getValue(propertyName);
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public int getOrdinal() {
            return delegate.getOrdinal();
        }

        @Override
        public Set<String> getPropertyNames() {
            return delegate.getPropertyNames();
        }
    }

    /**
     * Helper empty source (used when the factory returns no sources).
     */
//     private static class EmptyConfigSource implements ConfigSource {

        private final ConfigSourceFactory factory;

        EmptyConfigSource(ConfigSourceFactory factory) {
            this.factory = factory;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return "ConfigurableConfigSource-" + factory.toString();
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
     * Functional interface representing a factory that creates {@link ConfigSource}
     * instances. The contract matches the one used by SmallRye.
     */
    @FunctionalInterface
    interface ConfigSourceFactory {

        /**
         * Creates a collection of config sources.
         *
         * @param context the context supplied by the builder; may be ignored
         * @return an {@link Iterable} of {@link ConfigSource}s
         */
        Iterable<ConfigSource> getConfigSources(ConfigSourceContext context);
    }

    /**
     * Marker interface used by {@link ConfigSourceFactory}. The real SmallRye
     * implementation provides additional methods, but for our tests an empty
     * interface is sufficient.
     */
    interface ConfigSourceContext {
        // No methods required for the tests.
    }

    // -----------------------------------------------------------------------
    interface ConfigSourceInterceptor {
        // No methods needed for the tests.
    }

    interface ConfigSourceProvider {
        // No methods needed for the tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test case
//         builder = new SmallRyeConfigBuilder();
    }

    /**
     * Provides the data for {@link #withSourcesAddsConfigurableConfigSources}.
     *
     * <p>Each {@code Arguments} entry contains:
     * <ul>
     *   <li>a description (for readable test names)</li>
     *   <li>the array of factories to pass to {@code withSources}</li>
     *   <li>the expected number of sources after the call</li>
     *   <li>a list of expected source classes (always {@code ConfigurableConfigSource})</li>
     *   <li>a list of the exact factory instances that should be wrapped</li>
     * </ul>
     */
    private static Stream<Arguments> normalCasesProvider() {
        // 1) Empty array – no sources should be added
        // 2) Duplicate factories – each occurrence creates its own wrapper
        // 3) Large input – 100 distinct factories
        return Stream.of(arguments("Empty array – no sources added", new ConfigSourceFactory[0], 0, Collections.emptyList(), Collections.emptyList()), arguments("Duplicate factories – two wrappers for the same factory", new ConfigSourceFactory[] { new DummyFactory("dup"), new DummyFactory("dup") }, 2, List.of(SmallRyeConfigBuilder_withSources_3_Test.ConfigurableConfigSource.class, SmallRyeConfigBuilder_withSources_3_Test.ConfigurableConfigSource.class), List.of(new DummyFactory("dup"), new DummyFactory("dup"))), arguments("Large input – 100 factories", createDummyFactories(100), 100, Collections.nCopies(100, SmallRyeConfigBuilder_withSources_3_Test.ConfigurableConfigSource.class), List.of(createDummyFactories(100))));
    }

    /**
     * Retrieves the {@code ConfigSourceFactory} wrapped by a {@link ConfigurableConfigSource}
     * using reflection. The exact field name is not part of the public API, so we look for
     * the first field of type {@code ConfigSourceFactory}.
     */
//     private static ConfigSourceFactory getWrappedFactory(ConfigurableConfigSource source) {
//         try {
//             for (Field f : SmallRyeConfigBuilder_withSources_3_Test.ConfigurableConfigSource.class.getDeclaredFields()) {
//                 if (SmallRyeConfigBuilder_withSources_3_Test.ConfigSourceFactory.class.isAssignableFrom(f.getType())) {
//                     f.setAccessible(true);
//                     return (ConfigSourceFactory) f.get(source);
//                 }
//             }
//             fail("Unable to locate wrapped ConfigSourceFactory inside ConfigurableConfigSource");
//             // unreachable
//             return null;
//         } catch (IllegalAccessException e) {
//             throw new RuntimeException(e);
//         }
//     }

    /**
     * Creates an array of {@code count} distinct {@link DummyFactory} instances.
     */
//     private static ConfigSourceFactory[] createDummyFactories(int count) {
//         ConfigSourceFactory[] arr = new ConfigSourceFactory[count];
//         for (int i = 0; i < count; i++) {
//             arr[i] = new DummyFactory("factory" + i);
//         }
//         return arr;
//     }

    /**
     * Adds one or more {@link ConfigSourceFactory} instances to the builder.
     *
     * @param factories
     * 		the factories to add; must not be {@code null} and must not contain {@code null}
     * @return this builder (for fluent usage)
     * @throws NullPointerException
     * 		if {@code factories} is {@code null} or contains a {@code null} element
     */
//     public SmallRyeConfigBuilder withSources(ConfigSourceFactory... factories) {
//         if (factories == null) {
//             throw new NullPointerException("ConfigSourceFactory array is null");
//         }
//         for (ConfigSourceFactory factory : factories) {
//             if (factory == null) {
//                 throw new NullPointerException("ConfigSourceFactory element is null");
//             }
//             // The constructor of ConfigurableConfigSource invokes the factory, so any
//             // exception thrown by the factory propagates out of this method – exactly what
//             // the tests expect.
//             ConfigurableConfigSource wrapper = new ConfigurableConfigSource(factory);
//             sources.add(wrapper);
//         }
//         return this;
//     }

    /**
     * Adds one or more {@link ConfigSource} instances directly.
     *
     * <p>This overload is not used by the current tests but is provided for API
     * completeness.
     *
     * @param configSources
     * 		the config sources to add; must not be {@code null}
     * @return this builder
     * @throws NullPointerException
     * 		if {@code configSources} is {@code null} or contains a {@code null}
     */
//     public SmallRyeConfigBuilder withSources(ConfigSource... configSources) {
//         if (configSources == null) {
//             throw new NullPointerException("ConfigSource array is null");
//         }
//         for (ConfigSource cs : configSources) {
//             if (cs == null) {
//                 throw new NullPointerException("ConfigSource element is null");
//             }
//             sources.add(cs);
//         }
//         return this;
//     }

    /**
     * Returns an immutable snapshot of the config sources that have been added
     * to this builder.
     *
     * @return the list of config sources
     */
    public List<ConfigSource> getSources() {
        return Collections.unmodifiableList(new ArrayList<>(sources));
    }

//     public SmallRyeConfigBuilder withInterceptors(ConfigSourceInterceptor... interceptors) {
//         // No‑op for the purposes of these tests.
//         return this;
//     }

//     public SmallRyeConfigBuilder withSources(ConfigSourceProvider provider) {
//         // No‑op for the purposes of these tests.
//         return this;
//     }

    public List<ConfigSource> discoverSources() {
        // In the real implementation this would discover sources via the
        // ServiceLoader mechanism. Here we simply return the already added ones.
        return getSources();
    }

//     @Test
//     void withSingleSourceFactoryAddsConfigurableConfigSource() {
//         // when
//         SmallRyeConfigBuilder returned = builder.withSources(factoryOne);
//         // then
//         assertSame(builder, returned, "withSources should return the same builder instance for fluent usage");
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(1, sources.size(), "Exactly one ConfigSource should have been added");
//         assertTrue(sources.get(0) instanceof ConfigurableConfigSource, "The added ConfigSource should be an instance of ConfigurableConfigSource");
//     }

//     @Test
//     void withMultipleSourceFactoriesAddsAllConfigurableConfigSources() {
//         // when
//         SmallRyeConfigBuilder returned = builder.withSources(factoryOne, factoryTwo);
//         // then
//         assertSame(builder, returned, "withSources should return the same builder instance for fluent usage");
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(2, sources.size(), "Two ConfigSources should have been added");
//         assertTrue(sources.get(0) instanceof ConfigurableConfigSource, "First added ConfigSource should be an instance of ConfigurableConfigSource");
//         assertTrue(sources.get(1) instanceof ConfigurableConfigSource, "Second added ConfigSource should be an instance of ConfigurableConfigSource");
//     }

//     @ParameterizedTest(name = "{index} => {0}")
//     @MethodSource("normalCasesProvider")
//     void withSourcesAddsConfigurableConfigSources(String description, ConfigSourceFactory[] factories, int expectedSize, List<Class<?>> expectedTypes, List<ConfigSourceFactory> expectedWrappedFactories) {
//         // when
//         SmallRyeConfigBuilder returned = builder.withSources(factories);
//         // then
//         assertSame(builder, returned, "Method must return the original builder for fluent usage");
//         List<ConfigSource> sources = builder.getSources();
//         assertEquals(expectedSize, sources.size(), description + " – source list size");
//         // Verify each element is a ConfigurableConfigSource and wraps the correct factory
//         for (int i = 0; i < expectedSize; i++) {
//             ConfigSource cs = sources.get(i);
//             assertTrue(cs instanceof ConfigurableConfigSource, (description + " – element " + i) + " should be ConfigurableConfigSource");
//             ConfigSourceFactory wrapped = getWrappedFactory((ConfigurableConfigSource) cs);
//             assertSame(expectedWrappedFactories.get(i), wrapped, (description + " – wrapped factory at index ") + i);
//         }
//     }

    @Test
    void withSourcesNullArrayThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withSources((ConfigSourceFactory[]) null), "Passing a null var‑args array must throw NullPointerException");
    }

    @Test
    void withSourcesArrayContainingNullElementThrowsNPE() {
        ConfigSourceFactory[] factories = new ConfigSourceFactory[] { factoryOne, null, factoryTwo };
        assertThrows(NullPointerException.class, () -> builder.withSources(factories), "Array containing a null element should cause NullPointerException");
    }

    @Test
    void cumulativeCallsAccumulateSourcesInOrder() {
        // first call – one factory
        builder.withSources(factoryOne);
        // second call – two more factories
        builder.withSources(factoryTwo, factoryOne);
        List<ConfigSource> sources = builder.getSources();
        assertEquals(3, sources.size(), "Three ConfigSources should be present after two calls");
        // Verify order and wrapped factories
        assertSame(factoryOne, getWrappedFactory((ConfigurableConfigSource) sources.get(0)), "First source should wrap factoryOne");
        assertSame(factoryTwo, getWrappedFactory((ConfigurableConfigSource) sources.get(1)), "Second source should wrap factoryTwo");
        assertSame(factoryOne, getWrappedFactory((ConfigurableConfigSource) sources.get(2)), "Third source should wrap factoryOne again");
    }

    @Test
    void factoryThatThrowsRuntimeExceptionIsPropagated() {
        ConfigSourceFactory explodingFactory = classLoader -> {
            throw new RuntimeException("boom");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> builder.withSources(explodingFactory), "RuntimeException from factory must be propagated");
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void factoryThatThrowsIllegalArgumentExceptionIsPropagated() {
        ConfigSourceFactory illegalFactory = classLoader -> {
            throw new IllegalArgumentException("illegal");
        };
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> builder.withSources(illegalFactory), "IllegalArgumentException from factory must be propagated");
        assertEquals("illegal", ex.getMessage());
    }

    @Test
    void factoryThatThrowsErrorIsPropagated() {
        ConfigSourceFactory errorFactory = classLoader -> {
            throw new AssertionError("assertion error");
        };
        AssertionError err = assertThrows(AssertionError.class, () -> builder.withSources(errorFactory), "Error thrown by factory must be propagated");
        assertEquals("assertion error", err.getMessage());
    }
}