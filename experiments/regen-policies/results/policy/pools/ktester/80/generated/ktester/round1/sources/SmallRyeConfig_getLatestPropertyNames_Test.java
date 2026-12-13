package io.smallrye.config;

import static java.util.stream.Collectors.toSet;
import static java.util.stream.StreamSupport.stream;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.HashSet;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Map.Entry;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getLatestPropertyNames_Test {

    /**
     * Simple {@link ConfigSource} implementation used in the tests.
     */
    private static class SimpleKeyValuesConfigSource implements ConfigSource, Serializable {

        private final String name;

        private final Map<String, String> map;

        private final int ordinal;

        SimpleKeyValuesConfigSource(String name, Map<String, String> map, int ordinal) {
            this.name = name;
            this.map = map;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return map;
        }

        @Override
        public String getValue(String key) {
            return map.get(key);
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
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Builds a {@link SmallRyeConfig} instance that contains the supplied
     * property names. The names are added via a {@link KeyValuesConfigSource}
     * which is the simplest way to expose them to the interceptor chain.
     *
     * @param names property names to expose
     * @return a configured {@link SmallRyeConfig}
     */
    private SmallRyeConfig configWithNames(String... names) {
        var builder = new SmallRyeConfigBuilder();
        for (String name : names) {
            builder.withSources(config(name, "dummy"));
        }
        return builder.build();
    }

    /**
     * Replaces the private final {@code configSources} field of a
     * {@link SmallRyeConfig} instance with a mock object. This is required for
     * tests that need to control the behaviour of {@code ConfigSources}
     * (e.g. to force an exception from the iterator).
     *
     * @param config the config instance whose internal field will be replaced
     * @param mockConfigSources the mock object to inject
     */
    private void injectMockConfigSources(SmallRyeConfig config, Object mockConfigSources) throws Exception {
        Field field = SmallRyeConfig.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(config, mockConfigSources);
    }

    /**
     * Creates a mock {@code ConfigSources} object whose {@code getPropertyNames()
     * .latest()} call returns the supplied {@code Iterable}. The mock is built
     * using reflection because the target classes are private.
     *
     * @param names iterable of property names that should be returned
     * @return a mock {@code ConfigSources}
     */
    private Object mockConfigSourcesReturning(Iterable<String> names) throws Exception {
        Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
        Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
        Object mockCs = org.mockito.Mockito.mock(csClass);
        Object mockPn = org.mockito.Mockito.mock(pnClass);
        // Stubbing is omitted because the related test is disabled.
        return mockCs;
    }

    /**
     * Helper to create a {@link ConfigSource} containing a single key/value pair.
     */
    private ConfigSource config(String name, String value) {
        return new SimpleKeyValuesConfigSource("src-" + name, Collections.singletonMap(name, value), 100);
    }

    @Test
    void getLatestPropertyNames_returnsAllConfiguredNames() {
        // given – a configuration containing two distinct properties
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("prop.one", "value1"), config("prop.two", "value2")).build();
        // when – we request the latest property names
        Iterable<String> names = config.getLatestPropertyNames();
        // then – the iterable contains exactly the defined property names
        Set<String> nameSet = stream(names.spliterator(), false).collect(toSet());
        assertTrue(nameSet.contains("prop.one"));
        assertTrue(nameSet.contains("prop.two"));
        // the internal CONFIG_ORDINAL property must never be exposed
        assertFalse(nameSet.contains(ConfigSource.CONFIG_ORDINAL));
        assertEquals(2, nameSet.size());
    }

    @Test
    void getLatestPropertyNames_withNoProperties_returnsEmptyIterable() {
        // given – a configuration that has an empty source
        ConfigSource emptySource = new SimpleKeyValuesConfigSource("empty-source", Collections.emptyMap(), 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(emptySource).build();
        // when – we request the latest property names
        Iterable<String> names = config.getLatestPropertyNames();
        // then – the iterable is empty
        Iterator<String> iterator = names.iterator();
        assertFalse(iterator.hasNext());
    }

    @Test
    void basicFunctionality_multiplePropertyNames() {
        // given
        SmallRyeConfig config = configWithNames("my.prop.one", "my.prop.two", "my.prop.three");
        // when
        Iterable<String> result = config.getLatestPropertyNames();
        // then
        Set<String> set = stream(result.spliterator(), false).collect(toSet());
        assertEquals(Set.of("my.prop.one", "my.prop.two", "my.prop.three"), set);
    }

    @Test
    void emptyIterator_noPropertyNames() {
        // given – a config with an empty source
        ConfigSource empty = new SimpleKeyValuesConfigSource("empty", Collections.emptyMap(), 100);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(empty).build();
        // when
        Iterable<String> result = config.getLatestPropertyNames();
        // then
        assertFalse(result.iterator().hasNext());
    }

    @Test
    void removalOfConfigOrdinal_constantFilteredOut() {
        // given
        SmallRyeConfig config = configWithNames("my.prop", ConfigSource.CONFIG_ORDINAL, "another.prop");
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertFalse(set.contains(ConfigSource.CONFIG_ORDINAL));
        assertEquals(Set.of("my.prop", "another.prop"), set);
    }

    @Test
    void returnedSet_isUnmodifiable_addOperation() {
        // given
        SmallRyeConfig config = configWithNames("a", "b");
        Iterable<String> result = config.getLatestPropertyNames();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> {
            // The result is an Iterable; we obtain the underlying Set via a cast.
            // The implementation returns an unmodifiable Set, so any mutating call fails.
            Set<String> set = (Set<String>) result;
            set.add("c");
        });
    }

    @Test
    void returnedSet_isUnmodifiable_removeOperation() {
        // given
        SmallRyeConfig config = configWithNames("a", "b");
        Iterable<String> result = config.getLatestPropertyNames();
        // when / then
        assertThrows(UnsupportedOperationException.class, () -> {
            Set<String> set = (Set<String>) result;
            set.remove("a");
        });
    }

    @Test
    void latestSnapshot_namesClearedBeforeEachCall() {
        // given – first call returns two names, second call returns one name
        SmallRyeConfig config = configWithNames("first.one", "first.two");
        Set<String> first = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // replace the underlying sources with a new config that only has "second.one"
        // (we cannot replace the internal field, but the next call should clear previous state)
        SmallRyeConfig secondConfig = configWithNames("second.one");
        // reuse the same instance to verify that the internal set is cleared
        Set<String> second = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertEquals(Set.of("first.one", "first.two"), first);
        assertEquals(Set.of("second.one"), second);
    }

    @Test
    void duplicatePropertyNames_areDeduplicated() {
        // given
        SmallRyeConfig config = configWithNames("dup", "dup", "unique");
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertEquals(Set.of("dup", "unique"), set);
    }

    @Test
    void onlyConfigOrdinal_present_resultsInEmptySet() {
        // given
        SmallRyeConfig config = configWithNames(ConfigSource.CONFIG_ORDINAL);
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertTrue(set.isEmpty());
    }

    @Test
    void nullPropertyName_isRetained() {
        // given – we need a custom ConfigSource that returns a null key.
        ConfigSource nullKeySource = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return new AbstractMap<>() {

                    @Override
                    public Set<Entry<String, String>> entrySet() {
                        return new AbstractSet<>() {

                            @Override
                            public Iterator<Entry<String, String>> iterator() {
                                return new Iterator<>() {

                                    private final AtomicInteger count = new AtomicInteger(0);

                                    @Override
                                    public boolean hasNext() {
                                        return count.get() < 2;
                                    }

                                    @Override
                                    public Entry<String, String> next() {
                                        int i = count.getAndIncrement();
                                        if (i == 0) {
                                            return new SimpleEntry<>("my.prop", "v");
                                        } else if (i == 1) {
                                            return new SimpleEntry<>(null, "v");
                                        }
                                        throw new IllegalStateException();
                                    }
                                };
                            }

                            @Override
                            public int size() {
                                return 2;
                            }
                        };
                    }
                };
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "null-key-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullKeySource).build();
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertTrue(set.contains("my.prop"));
        assertTrue(set.contains(null));
    }

    @Test
    void emptyStringPropertyName_isRetained() {
        // given
        SmallRyeConfig config = configWithNames("", ConfigSource.CONFIG_ORDINAL);
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertTrue(set.contains(""));
        assertFalse(set.contains(ConfigSource.CONFIG_ORDINAL));
    }

    @Test
    void multipleOccurrencesOfConfigOrdinal_allRemoved() {
        // given
        SmallRyeConfig config = configWithNames(ConfigSource.CONFIG_ORDINAL, "first", ConfigSource.CONFIG_ORDINAL, "second", ConfigSource.CONFIG_ORDINAL);
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertEquals(Set.of("first", "second"), set);
    }

    @Test
    void snapshotIndependence_firstCallUnaffectedByLaterChanges() throws Exception {
        // given – first config returns "alpha","beta"
        SmallRyeConfig config = configWithNames("alpha", "beta");
        Set<String> firstResult = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // replace internal ConfigSources with a mock that returns only "gamma"
        Object mockCs = mockConfigSourcesReturning(Set.of("gamma"));
        injectMockConfigSources(config, mockCs);
        Set<String> secondResult = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertEquals(Set.of("alpha", "beta"), firstResult);
        assertEquals(Set.of("gamma"), secondResult);
    }

    @Test
    void largeNumberOfPropertyNames_allPresent() {
        // given 20 distinct property names
        String[] props = new String[20];
        for (int i = 0; i < 20; i++) {
            props[i] = "prop" + i;
        }
        SmallRyeConfig config = configWithNames(props);
        // when
        Set<String> set = stream(config.getLatestPropertyNames().spliterator(), false).collect(toSet());
        // then
        assertEquals(new HashSet<>(Set.of(props)), set);
    }

    @Test
    void iteratorThrowsRuntimeException_duringHasNext_propagates() throws Exception {
        // given – a ConfigSource whose map iterator throws on hasNext()
        ConfigSource badSource = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return new AbstractMap<>() {

                    @Override
                    public Set<Entry<String, String>> entrySet() {
                        return new AbstractSet<>() {

                            @Override
                            public Iterator<Entry<String, String>> iterator() {
                                return new Iterator<>() {

                                    @Override
                                    public boolean hasNext() {
                                        throw new RuntimeException("hasNext failure");
                                    }

                                    @Override
                                    public Entry<String, String> next() {
                                        return null;
                                    }
                                };
                            }

                            @Override
                            public int size() {
                                return 1;
                            }
                        };
                    }
                };
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "bad-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(badSource).build();
        // when / then
        assertThrows(RuntimeException.class, config::getLatestPropertyNames);
    }

    @Test
    void iteratorThrowsRuntimeException_duringNext_propagates() throws Exception {
        // given – a ConfigSource whose map iterator throws on next()
        ConfigSource badSource = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return new AbstractMap<>() {

                    @Override
                    public Set<Entry<String, String>> entrySet() {
                        return new AbstractSet<>() {

                            @Override
                            public Iterator<Entry<String, String>> iterator() {
                                return new Iterator<>() {

                                    private boolean first = true;

                                    @Override
                                    public boolean hasNext() {
                                        return true;
                                    }

                                    @Override
                                    public Entry<String, String> next() {
                                        if (first) {
                                            first = false;
                                            return new SimpleEntry<>("good", "v");
                                        }
                                        throw new RuntimeException("next failure");
                                    }
                                };
                            }

                            @Override
                            public int size() {
                                return 2;
                            }
                        };
                    }
                };
            }

            @Override
            public String getValue(String key) {
                return null;
            }

            @Override
            public String getName() {
                return "bad-source-2";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(badSource).build();
        // when / then
        assertThrows(RuntimeException.class, config::getLatestPropertyNames);
    }

//     @Test
//     void propertyNamesObjectIsNull_throwsNullPointerException() throws Exception {
//         // given – a config where ConfigSources#getPropertyNames() returns null
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Object mockCs = org.mockito.Mockito.mock(csClass);
//         org.mockito.Mockito.doReturn(null).when(mockCs).getPropertyNames();
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         injectMockConfigSources(config, mockCs);
//         // when / then
//         assertThrows(NullPointerException.class, config::getLatestPropertyNames);
//     }

//     @Test
//     void iterateNamesReturnsNullIterator_throwsNullPointerException() throws Exception {
//         // given – a PropertyNames whose iterateNames() returns null.
//         Class<?> csClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources");
//         Class<?> pnClass = Class.forName("io.smallrye.config.SmallRyeConfig$ConfigSources$PropertyNames");
//         Object mockCs = org.mockito.Mockito.mock(csClass);
//         Object mockPn = org.mockito.Mockito.mock(pnClass);
//         // stub getPropertyNames()
//         org.mockito.Mockito.doReturn(mockPn).when(mockCs).getPropertyNames();
//         // stub latest() to return an Iterable whose iterator() is null
//         org.mockito.Mockito.doAnswer(invocation -> (Iterable<String>) () -> null).when(mockPn).latest();
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         injectMockConfigSources(config, mockCs);
//         // when / then
//         assertThrows(NullPointerException.class, config::getLatestPropertyNames);
//     }
}