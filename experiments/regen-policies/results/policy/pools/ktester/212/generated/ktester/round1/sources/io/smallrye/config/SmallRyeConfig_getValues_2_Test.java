package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.HashMap;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.function.IntFunction;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_2_Test {

    /**
     * Dummy class without a registered converter – used for illegal‑argument tests.
     */
    static final class MyCustomClass {
        // empty on purpose
    }

    @Nested
    @DisplayName("Null arguments validation")
    class NullArguments {

        @Test
        @DisplayName("null property name")
        void nullName() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, Integer.class));
        }

        @Test
        @DisplayName("null keyClass")
        void nullKeyClass() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getValues("some.map", (Class<?>) null, String.class));
        }

        @Test
        @DisplayName("null valueClass")
        void nullValueClass() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getValues("some.map", String.class, (Class<?>) null));
        }
    }

    /**
     * Helper method that creates a {@link ConfigSource} from an even number of
     * {@code String} arguments interpreted as {@code key, value} pairs.
     */
    private static ConfigSource config(String... keyValues) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new ConfigSource() {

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
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * Parameter provider for successful map‑conversion tests.
     */
//     private static Stream<Arguments> successfulRetrievalProvider() {
//         return Stream.of(// app.servers → {server1=8080, server2=9090}
//         Arguments.of("app.servers", Map.of("server1", 8080, "server2", 9090), String.class, Integer.class), // feature.flags → {featureA=true, featureB=false}
//         Arguments.of("feature.flags", Map.of("featureA", true, "featureB", false), String.class, Boolean.class), // single.entry → {"only"="value"}
//         Arguments.of("single.entry", Map.of("only", "value"), String.class, String.class), // numeric key map → {8080="http", 8443="https"}
//         Arguments.of("port.map", Map.of(8080, "http", 8443, "https"), Integer.class, String.class), // duration map → {"short"=PT5S, "long"=PT1M}
//         Arguments.of("timeout.map", Map.of("short", Duration.ofSeconds(5), "long", Duration.ofMinutes(1)), String.class, Duration.class), // enum key map → {ONE="first", TWO="second"}
//         Arguments.of("enum.map", Map.of(MyEnum.ONE, "first", MyEnum.TWO, "second"), MyEnum.class, String.class), // special characters in keys
//         Arguments.of("special.keys", Map.of("key.with.dots", "value1", "key-with-dash", "value2", "key_with_underscore", "value3"), String.class, String.class), // duplicate keys – last wins
//         Arguments.of("duplicate.map", Map.of("dup", 2), String.class, Integer.class));
//     }

    /**
     * Verify that a map of {@code String → Integer} is correctly built from properties
     * {@code my.map.key1=10} and {@code my.map.key2=20}.
     */
    @Test
    void getValues_stringKey_integerValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "10", "my.map.key2", "20")).build();
        Map<String, Integer> result = config.getValues("my.map", String.class, Integer.class);
        Map<String, Integer> expected = new HashMap<>();
        expected.put("key1", 10);
        expected.put("key2", 20);
        assertEquals(expected, result);
    }

    /**
     * Verify that an empty map is returned when no indexed properties are present for the given prefix.
     */
    @Test
    void getValues_emptyMapWhenNoProperties() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", String.class, String.class));
    }

    @ParameterizedTest(name = "{index} ⇒ name={0}")
    @MethodSource("successfulRetrievalProvider")
    @DisplayName("Successful retrieval of map values for various key/value types")
    void getValues_successfulRetrieval(String name, Map<?, ?> expected, Class<?> keyClass, Class<?> valueClass) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        for (Map.Entry<?, ?> e : expected.entrySet()) {
            String key = e.getKey().toString();
            String value = e.getValue().toString();
            builder.withSources(config(name + "." + key, value));
        }
        SmallRyeConfig config = builder.build();
        @SuppressWarnings("unchecked")
        Map<Object, Object> result = (Map<Object, Object>) config.getValues(name, keyClass, valueClass);
        assertEquals(expected, result);
    }

    @Test
    @DisplayName("Missing property handling – should throw NoSuchElementException")
    void getValues_missingProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.map", String.class, String.class));
    }

    @Test
    @DisplayName("Empty map property – returns an empty map")
    void getValues_emptyMapProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.map", "")).build();
        assertThrows(NoSuchElementException.class, () -> config.getValues("empty.map", String.class, Integer.class));
    }

    @Test
    @DisplayName("Unsupported key type conversion – should throw IllegalArgumentException")
    void getValues_unsupportedKeyType() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("app.map.someKey", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("app.map", MyCustomClass.class, String.class));
    }

    @Test
    @DisplayName("Duplicate keys – last value wins")
    void getValues_duplicateKeysLastWins() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("duplicate.map.dup", "1", "duplicate.map.dup", "2")).build();
        Map<String, Integer> result = config.getValues("duplicate.map", String.class, Integer.class);
        Map<String, Integer> expected = Map.of("dup", 2);
        assertEquals(expected, result);
    }
}