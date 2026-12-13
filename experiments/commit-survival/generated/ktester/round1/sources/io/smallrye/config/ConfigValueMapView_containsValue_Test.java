package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_containsValue_Test {

    /**
     * The map view under test.
     */
    private ConfigValueMapView view;

    /**
     * A convenient reference to the same view as a {@link Map}.
     */
    private Map<String, String> asMap;

    /**
     * Custom object whose {@code equals} method returns {@code true}
     * when compared to a {@link String} that matches the supplied {@code target}.
     */
    private static final class EqualsString {

        private final String target;

        EqualsString(String target) {
            this.target = target;
        }

        @Override
        public boolean equals(Object o) {
            if (o instanceof String) {
                return target.equals(o);
            }
            if (o instanceof EqualsString) {
                return target.equals(((EqualsString) o).target);
            }
            return false;
        }

        @Override
        public int hashCode() {
            return target.hashCode();
        }

        @Override
        public String toString() {
            return "EqualsString[" + target + "]";
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build the delegate map exactly as the original test class does.
        Map<String, ConfigValue> delegate = new HashMap<>();
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        delegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").// value is null
        build());
        // explicit null entry
        delegate.put("my.null", null);
        view = new ConfigValueMapView(delegate);
        // The view implements Map<String,String>, so we can keep a reference typed as Map.
        asMap = view;
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        view = null;
        asMap = null;
    }

    /**
     * Supplies all test cases described in the JSON document.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>a {@code Map<String, ConfigValue>} delegate to be wrapped</li>
     *   <li>the value passed to {@code containsValue}</li>
     *   <li>the expected boolean result</li>
     *   <li>a textual description used as the assertion message</li>
     * </ul>
     */
    private static Stream<Arguments> provideContainsValueCases() {
        // 1. map contains "alpha"
        Map<String, ConfigValue> mapAlpha = new HashMap<>();
        mapAlpha.put("k", ConfigValue.builder().withName("k").withValue("alpha").build());
        // 2. map contains "alpha" and "beta"
        Map<String, ConfigValue> mapTwo = new HashMap<>();
        mapTwo.put("key1", ConfigValue.builder().withName("key1").withValue("value1").build());
        mapTwo.put("key2", ConfigValue.builder().withName("key2").withValue("value2").build());
        // 3. map with empty string value
        Map<String, ConfigValue> mapEmpty = new HashMap<>();
        mapEmpty.put("k", ConfigValue.builder().withName("k").withValue("").build());
        // 4. map with numeric string
        Map<String, ConfigValue> mapNumeric = new HashMap<>();
        mapNumeric.put("k", ConfigValue.builder().withName("k").withValue("123").build());
        // 5. map with a null ConfigValue entry
        Map<String, ConfigValue> mapNullEntry = new HashMap<>();
        mapNullEntry.put("nullKey", null);
        // 6. map with ConfigValue whose value is null
        Map<String, ConfigValue> mapNullValue = new HashMap<>();
        mapNullValue.put("nullVal", ConfigValue.builder().withName("nullVal").build());
        // 7. empty map
        Map<String, ConfigValue> emptyMap = Collections.emptyMap();
        return Stream.of(// containsValue("alpha") → true
        Arguments.of(mapAlpha, "alpha", true, "The map contains the string \"alpha\"; containsValue should return true."), // containsValue("beta") → false
        Arguments.of(mapAlpha, "beta", false, "The map does not contain the string \"beta\"; containsValue should return false."), // containsValue(null) on map without null → false
        Arguments.of(mapAlpha, null, false, "The map does not contain a null value; containsValue(null) should return false."), // containsValue(null) on map with explicit null entry → true
        Arguments.of(mapNullEntry, null, true, "The map contains a null entry; containsValue(null) should return true."), // containsValue(null) on map with ConfigValue that has null value → true
        Arguments.of(mapNullValue, null, true, "The map contains a ConfigValue with a null value; containsValue(null) should return true."), // containsValue(Integer) → false (type mismatch)
        Arguments.of(mapAlpha, 123, false, "A non‑String object (Integer) is passed; since the map stores only Strings, containsValue should return false."), // containsValue on empty map → false
        Arguments.of(emptyMap, "any", false, "The map is empty; any value lookup should return false."), // containsValue("value2") on map with two entries → true
        Arguments.of(mapTwo, "value2", true, "Map contains two entries {\"key1\":\"value1\", \"key2\":\"value2\"}. The value \"value2\" is present, so containsValue should return true."), // containsValue(\"\") on map with empty string → true
        Arguments.of(mapEmpty, "", true, "Map contains an empty string value {\"k\":\"\"}. Searching for \"\" must return true."), // containsValue(\"123\") on map with numeric string → true
        Arguments.of(mapNumeric, "123", true, "Map stores the numeric string {\"k\":\"123\"}. containsValue(\"123\") should return true."), // containsValue(StringBuilder) with same characters → false
        Arguments.of(mapAlpha, new StringBuilder("alpha"), false, "Map contains the string \"alpha\" but the argument is a StringBuilder with the same characters. Since StringBuilder does not equal a String, containsValue should return false."), // containsValue(custom EqualsString) that equals "alpha" → true
        Arguments.of(mapAlpha, new EqualsString("alpha"), true, "Map contains the string \"alpha\". The argument is a custom object whose equals(Object) returns true when compared to the string \"alpha\". containsValue should therefore return true."), // containsValue(custom EqualsString) that equals "beta" → false
        Arguments.of(mapAlpha, new EqualsString("beta"), false, "Map contains the string \"alpha\". The custom object equals only \"beta\", so containsValue should return false."));
    }

    @Test
    void containsExistingNonNullValue() {
        // given
        String expected = "1234";
        // when
        boolean result = asMap.containsValue(expected);
        // then
        assertTrue(result, "Map should contain the non‑null value \"1234\"");
    }

    @Test
    void containsExistingNullValue() {
        // given
        // The map contains two entries with a null value.
        // when
        boolean result = asMap.containsValue(null);
        // then
        assertTrue(result, "Map should report that it contains a null value");
    }

    @Test
    void doesNotContainAbsentValue() {
        // given
        String absent = "does-not-exist";
        // when
        boolean result = asMap.containsValue(absent);
        // then
        assertFalse(result, "Map must return false for a value that is not present");
    }

    @Test
    void doesNotContainValueOfDifferentType() {
        // given
        // Map holds Strings, not Integers.
        Integer notAString = 1234;
        // when
        boolean result = asMap.containsValue(notAString);
        // then
        assertFalse(result, "Map should return false when the searched value is of an incompatible type");
    }

    @ParameterizedTest(name = "{3}")
    @MethodSource("provideContainsValueCases")
    @DisplayName("parameterised containsValue scenarios")
    void testContainsValueParameterized(Map<String, ConfigValue> delegate, Object value, boolean expected, String description) {
        // Re‑initialise the view with the scenario‑specific delegate map.
        view = new ConfigValueMapView(delegate);
        asMap = view;
        boolean result = asMap.containsValue(value);
        assertEquals(expected, result, description);
    }
}
