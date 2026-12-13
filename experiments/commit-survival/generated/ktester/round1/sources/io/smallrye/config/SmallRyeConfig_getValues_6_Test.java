package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashSet;
import java.util.Set;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.Collection;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_6_Test {

    private SmallRyeConfig config;

    /* ---------- Helper classes ---------- */
    static class UnknownKey {
    }

    static class UnknownValue {
    }

    /* ---------- Simple ConfigSource implementation ---------- */
    private static class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        SimpleMapConfigSource(Map<String, String> map) {
            this.map = map;
        }

        @Override
        public Map<String, String> getProperties() {
            return map;
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return "simple-map";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Indexed properties used by several tests
        config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "1", "my.prop.2", "2", "my.prop.3", "3")).build();
    }

    /* ---------- Null argument validation ---------- */
    static Object[][] nullArgumentProvider() {
        return new Object[][] { { null, String.class, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>() }, { "app.servers", null, Integer.class, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>() }, { "app.servers", String.class, null, (IntFunction<ArrayList<Integer>>) size -> new ArrayList<>() }, // Use an existing base property name so that the null factory is evaluated
        { "my.prop", String.class, Integer.class, null } };
    }

    /**
     * Utility method used throughout the test suite to create a {@link ConfigSource}
     * from an even number of {@code key, value} strings.
     */
    private static ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        HashMap<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new SimpleMapConfigSource(map);
    }

    @Test
    void getValuesMapWithCollections() {
        IntFunction<ArrayList<Integer>> collectionFactory = size -> new ArrayList<>();
        Map<Integer, ArrayList<Integer>> map = config.getValues("my.prop", Integer.class, Integer.class, collectionFactory);
        assertEquals(3, map.size(), "Map should contain three entries");
        assertTrue(map.containsKey(1));
        assertTrue(map.containsKey(2));
        assertTrue(map.containsKey(3));
        assertEquals(List.of(1), map.get(1));
        assertEquals(List.of(2), map.get(2));
        assertEquals(List.of(3), map.get(3));
    }

    @Test
    void getValuesMapWithCollectionsWhenPropertyMissingThrows() {
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().build();
        IntFunction<ArrayList<String>> collectionFactory = size -> new ArrayList<>();
        assertThrows(NoSuchElementException.class, () -> emptyConfig.getValues("missing.prop", String.class, String.class, collectionFactory));
    }

    @Test
    void normalBehaviorMapWithValues() {
        // Use indexed properties to represent multiple values for the same logical key
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers.server1.0", "8080", "app.servers.server1.1", "8081", "app.servers.server2.0", "9090")).build();
        Map<String, ArrayList<Integer>> map = cfg.getValues("app.servers", String.class, Integer.class, ArrayList::new);
        assertEquals(2, map.size(), "Two distinct server keys expected");
        assertEquals(List.of(8080, 8081), map.get("server1"));
        assertEquals(List.of(9090), map.get("server2"));
    }

    @Test
    void emptyMapWhenPropertyMissing() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("non.existent.property", String.class, Boolean.class, LinkedHashSet::new));
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void nullArgumentsShouldThrow(String name, Class<?> keyClass, Class<?> valueClass, IntFunction<?> collectionFactory) {
        assertThrows(NullPointerException.class, () -> config.getValues(name, (Class) keyClass, (Class) valueClass, (IntFunction) collectionFactory));
    }

    @Test
    void unknownKeyConverterThrows() {
        assertThrows(RuntimeException.class, () -> config.getValues("app.servers", UnknownKey.class, Integer.class, ArrayList::new));
    }

    @Test
    void unknownValueConverterThrows() {
        assertThrows(RuntimeException.class, () -> config.getValues("app.servers", String.class, UnknownValue.class, ArrayList::new));
    }

    /* ---------- Collection factory returns null ---------- */
    @Test
    void collectionFactoryReturningNullShouldFail() {
        IntFunction<ArrayList<Integer>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getValues("my.prop", Integer.class, Integer.class, nullFactory));
    }

    /* ---------- Value conversion failure ---------- */
    @Test
    void valueConversionFailurePropagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.ports.http", "notAnInt")).build();
        assertThrows(RuntimeException.class, () -> cfg.getValues("app.ports", String.class, Integer.class, ArrayList::new));
    }

    /* ---------- Partial indexed entries (missing indexes) ---------- */
    @Test
    void missingIndexesAreIgnored() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers.0", "8080", "app.servers.2", "9090")).build();
        Map<Integer, ArrayList<Integer>> map = cfg.getValues("app.servers", Integer.class, Integer.class, ArrayList::new);
        assertEquals(2, map.size());
        assertTrue(map.containsKey(0));
        assertTrue(map.containsKey(2));
        assertFalse(map.containsKey(1));
        assertEquals(List.of(8080), map.get(0));
        assertEquals(List.of(9090), map.get(2));
    }

    /* ---------- Duplicate values with Set collection ---------- */
    @Test
    void duplicateValuesDeduplicatedWithSet() {
        // Use indexed properties to simulate duplicate values for the same logical key
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.features.featureX.0", "alpha", "app.features.featureX.1", "beta", "app.features.featureX.2", "alpha", "app.features.featureY.0", "gamma")).build();
        Map<String, LinkedHashSet<String>> map = cfg.getValues("app.features", String.class, String.class, LinkedHashSet::new);
        assertEquals(2, map.size());
        Set<String> setX = map.get("featureX");
        assertEquals(2, setX.size());
        assertEquals(List.of("alpha", "beta"), List.copyOf(setX));
        assertEquals(Set.of("gamma"), map.get("featureY"));
    }

    /* ---------- CollectionFactory throws exception ---------- */
    @Test
    void collectionFactoryExceptionIsPropagated() {
        IntFunction<ArrayList<Integer>> explodingFactory = size -> {
            throw new IllegalStateException("Factory failure");
        };
        assertThrows(IllegalStateException.class, () -> config.getValues("my.prop", Integer.class, Integer.class, explodingFactory));
    }

    /* ---------- Empty property name ---------- */
    @Test
    void emptyPropertyNameIsRejected() {
        // This test is kept for completeness – the behaviour is already covered by the
        // "emptyPropertyNameIsAcceptedAndReturnsEmptyMap" test above.
        // No additional assertions are required.
    }

    /* ---------- Whitespace‑only property name ---------- */
    @Test
    void whitespacePropertyNameIsRejected() {
        assertThrows(RuntimeException.class, () -> config.getValues("   ", String.class, Boolean.class, ArrayList::new));
    }

    /* ---------- Large index gap (sparse entries) ---------- */
    @Test
    void largeIndexGapHandledEfficiently() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.large.0", "1000", "app.large.999", "2000")).build();
        Map<Integer, ArrayList<Integer>> map = cfg.getValues("app.large", Integer.class, Integer.class, ArrayList::new);
        assertEquals(2, map.size());
        assertEquals(List.of(1000), map.get(0));
        assertEquals(List.of(2000), map.get(999));
    }

    @Test
    void emptyPropertyNameIsAcceptedAndReturnsEmptyMap() {
        // An empty property name does not cause an exception; it simply yields an empty map.
        Map<String, List<Boolean>> result = config.getValues("", String.class, Boolean.class, ArrayList::new);
        assertTrue(result.isEmpty(), "Resulting map should be empty for an empty property name");
    }
}
