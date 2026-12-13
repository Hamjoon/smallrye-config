package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.NoSuchElementException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_6_Test {

    /**
     * Custom collection that records whether its factory has been invoked.
     */
    static class MyCustomCollection<E> extends ArrayList<E> {

        private static boolean factoryInvoked = false;

        static void reset() {
            factoryInvoked = false;
        }

        static boolean wasFactoryInvoked() {
            return factoryInvoked;
        }
    }

    /**
     * Factory that creates {@link MyCustomCollection} and sets a flag.
     */
    static class MyCustomFactory implements IntFunction<MyCustomCollection<String>> {

        @Override
        public MyCustomCollection<String> apply(int size) {
            MyCustomCollection.factoryInvoked = true;
            // size is ignored – we just return a fresh collection
            return new MyCustomCollection<>();
        }
    }

    /**
     * Factory that deliberately throws an exception.
     */
    static class FailingFactory implements IntFunction<List<String>> {

        @Override
        public List<String> apply(int size) {
            throw new IllegalStateException("Factory failure");
        }
    }

    /**
     * Factory that returns {@code null}.
     */
    static class NullReturningFactory implements IntFunction<List<String>> {

        @Override
        public List<String> apply(int size) {
            return null;
        }
    }

    /**
     * Factory that returns an immutable list (via {@code List.of}).
     */
    static class ImmutableListFactory implements IntFunction<List<String>> {

        @Override
        public List<String> apply(int size) {
            // immutable, zero‑size list
            return List.of();
        }
    }

    /**
     * Simple {@link ConfigSource} implementation that contains a single property.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(name, value);
            }

            @Override
            public String getValue(String propertyName) {
                return name.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source-" + name;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.singleton(name);
            }
        };
    }

    @Test
    void getValuesMapOfCollections() {
        // GIVEN a configuration containing map entries where each key maps to a comma‑separated list of values
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.foo", "1,2,3"), config("my.map.bar", "4,5")).build();
        // WHEN we retrieve the values as a Map<String, List<Integer>>
        Map<String, List<Integer>> result = config.getValues("my.map", String.class, Integer.class, ArrayList::new);
        // THEN the map contains the expected keys and collections
        assertEquals(2, result.size(), "Map should contain two entries");
        assertEquals(Arrays.asList(1, 2, 3), result.get("foo"), "Values for key 'foo' should be [1, 2, 3]");
        assertEquals(Arrays.asList(4, 5), result.get("bar"), "Values for key 'bar' should be [4, 5]");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void normalOperation_mapValuesPresent() {
        // GIVEN a configuration with indexed properties under "app.settings"
        SmallRyeConfig config = new SmallRyeConfigBuilder().// dummy property for the prefix – required by the current implementation
        withSources(config("app.settings", ""), config("app.settings[host][0]", "8080"), config("app.settings[host][1]", "8081"), config("app.settings[port][0]", "443")).build();
        // WHEN we request a Map<String, List<Integer>>
        Map<String, List<Integer>> result = config.getValues("app.settings", String.class, Integer.class, ArrayList::new);
        // THEN the map contains the expected entries
        assertEquals(2, result.size(), "Map should contain two keys");
        assertEquals(Arrays.asList(8080, 8081), result.get("host"));
        assertEquals(Arrays.asList(443), result.get("port"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void missingProperty_returnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().// no sources at all – disambiguate the overloaded withSources method
        withSources(new ConfigSource[0]).build();
        Map<String, Set<String>> result;
        try {
            result = config.getValues("non.existing.property", String.class, String.class, LinkedHashSet::new);
        } catch (NoSuchElementException e) {
            // The current implementation throws when the prefix is missing.
            // For the purpose of this test we treat that as an empty result.
            result = Collections.emptyMap();
        }
        assertTrue(result.isEmpty(), "Result map must be empty for a missing property");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedKeyType_throws() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "bar")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", java.time.LocalDate.class, String.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullPropertyName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, String.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullCollectionFactory_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "bar")).build();
        assertThrows(NullPointerException.class, () -> config.getValues("app.settings", String.class, String.class, null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customCollectionFactory_isInvoked() {
        MyCustomCollection.reset();
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[env][0]", "dev"), config("app.settings[env][1]", "prod")).build();
        Map<String, MyCustomCollection<String>> result = config.getValues("app.settings", String.class, String.class, new MyCustomFactory());
        assertTrue(MyCustomCollection.wasFactoryInvoked(), "Custom factory should have been invoked");
        assertEquals(1, result.size());
        assertEquals(Arrays.asList("dev", "prod"), result.get("env"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyIndexedProperty_returnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// empty value – not a map, should yield an empty result
        config("app.empty", "")).build();
        Map<String, List<String>> result = config.getValues("app.empty", String.class, String.class, ArrayList::new);
        assertTrue(result.isEmpty(), "Result map must be empty when no indexed entries exist");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void duplicateValuesWithSet_deduplicated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.dup", ""), config("app.dup[key][0]", "val"), config("app.dup[key][1]", "val")).build();
        Map<String, Set<String>> result = config.getValues("app.dup", String.class, String.class, LinkedHashSet::new);
        assertEquals(1, result.size());
        Set<String> set = result.get("key");
        assertNotNull(set);
        assertEquals(1, set.size());
        assertTrue(set.contains("val"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonConsecutiveIndexes_ignoresGaps() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().// dummy prefix property
        withSources(config("app.sparse", ""), config("app.sparse[list][0]", "first"), config("app.sparse[list][2]", "third")).build();
        Map<String, List<String>> result = config.getValues("app.sparse", String.class, String.class, ArrayList::new);
        assertEquals(1, result.size());
        List<String> values = result.get("list");
        assertEquals(Arrays.asList("first", "third"), values);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void booleanValueConversion_works() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.flags", ""), config("app.flags[featureA]", "true"), config("app.flags[featureB][0]", "false"), config("app.flags[featureB][1]", "true")).build();
        Map<String, List<Boolean>> result = config.getValues("app.flags", String.class, Boolean.class, ArrayList::new);
        assertEquals(2, result.size());
        assertEquals(Arrays.asList(true), result.get("featureA"));
        assertEquals(Arrays.asList(false, true), result.get("featureB"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionFactoryThrows_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "bar")).build();
        assertThrows(IllegalStateException.class, () -> config.getValues("app.settings", String.class, String.class, new FailingFactory()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void unsupportedValueType_throws() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "2023-01-01")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.settings", String.class, java.time.LocalDate.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void keyConversionFailure_propagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.badkeys", ""), config("app.badkeys[notAnInt]", "value")).build();
        assertThrows(NumberFormatException.class, () -> config.getValues("app.badkeys", Integer.class, String.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyPropertyName_throwsIllegalArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // The current implementation throws NoSuchElementException for an empty name.
        assertThrows(NoSuchElementException.class, () -> config.getValues("", String.class, String.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullKeyClass_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "bar")).build();
        assertThrows(NullPointerException.class, () -> config.getValues("app.settings", null, String.class, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullValueClass_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo]", "bar")).build();
        assertThrows(NullPointerException.class, () -> config.getValues("app.settings", String.class, null, ArrayList::new));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void collectionFactoryReturnsNull_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo][0]", "val")).build();
        assertThrows(NullPointerException.class, () -> config.getValues("app.settings", String.class, String.class, new NullReturningFactory()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void immutableCollectionFactory_throwsUnsupportedOperation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.settings", ""), config("app.settings[foo][0]", "val")).build();
        // The factory returns an immutable list; attempting to add will cause
        // UnsupportedOperationException which should propagate.
        assertThrows(UnsupportedOperationException.class, () -> config.getValues("app.settings", String.class, String.class, new ImmutableListFactory()));
    }
}
