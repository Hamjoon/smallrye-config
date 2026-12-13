package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /** A minimal {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = properties != null ? properties : Collections.emptyMap();
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /** A minimal {@link ConfigSourceContext} implementation – all methods return empty / null values. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        @Override
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    /** Helper method to create a ConfigurableConfigSource with a given factory implementation. */
    private ConfigurableConfigSource createConfigurable(ConfigSourceFactory factory) {
        return new ConfigurableConfigSource(factory);
    }

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = createConfigurable(new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        });

        assertNotNull(source.getProperties());
        assertTrue(source.getProperties().isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = createConfigurable(new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        });

        assertNotNull(source.getPropertyNames());
        assertTrue(source.getPropertyNames().isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = createConfigurable(new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        });

        assertNull(source.getValue("any.property"));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        class MyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        }

        ConfigSourceFactory factory = new MyFactory();
        ConfigurableConfigSource source = createConfigurable(factory);
        assertEquals(MyFactory.class.getName(), source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityIfPresent() {
        ConfigSourceFactory factoryWithPriority = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(250);
            }
        };

        ConfigurableConfigSource source = createConfigurable(factoryWithPriority);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        ConfigSourceFactory factoryWithoutPriority = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        };

        ConfigurableConfigSource source = createConfigurable(factoryWithoutPriority);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MP Config API (usually 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsTheSameInstance() {
        ConfigSourceFactory factory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        };
        ConfigurableConfigSource source = createConfigurable(factory);
        assertSame(factory, source.getFactory());
    }

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // leaf ConfigSource that will appear in the final flattened list
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("k", "v"));

        // inner ConfigurableConfigSource that returns the leaf
        ConfigSourceFactory innerFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.singletonList(leaf);
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(200);
            }
        };
        ConfigurableConfigSource innerConfigurable = createConfigurable(innerFactory);

        // outer ConfigurableConfigSource that returns a mix of a normal source and the inner configurable
        SimpleConfigSource normal = new SimpleConfigSource("normal", 150, Collections.emptyMap());

        ConfigSourceFactory outerFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                List<ConfigSource> list = new ArrayList<>();
                list.add(normal);
                list.add(innerConfigurable); // nested configurable
                return list;
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.of(300);
            }
        };
        ConfigurableConfigSource outerConfigurable = createConfigurable(outerFactory);

        // invoke the method under test
        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: normal (first), then leaf (flattened from inner configurable)
        assertEquals(2, result.size());
        assertSame(normal, result.get(0));
        assertSame(leaf, result.get(1));
    }

    @Test
    public void testGetConfigSourcesHandlesEmptyIterable() {
        ConfigSourceFactory emptyFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        };
        ConfigurableConfigSource source = createConfigurable(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
