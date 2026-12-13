package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_putRootValue_Test {

    private KeyMap<String> map;

    // ---------- Group: putRootValueWithDifferentGenericType ----------
    @Nested
    class IntegerMapTests {

        private KeyMap<Integer> intMap;

        @BeforeEach
        void init() {
            intMap = new KeyMap<>();
        }

        @ParameterizedTest(name = "{index} => rootValue={0}, expected={1}")
        @MethodSource("provideIntegerCases")
        void putRootValue_WithInteger(Integer rootValue, Integer expected) {
            // If we expect a previous value, pre‑populate the map with it so that the
            // subsequent putRootValue call can return it.
            if (expected != null) {
                intMap.putRootValue(expected);
            }
            Integer result = intMap.putRootValue(rootValue);
            assertEquals(expected, result, () -> "putRootValue should return " + expected + " when inserting " + rootValue);
        }

        private static Stream<Arguments> provideIntegerCases() {
            return Stream.of(// First insertion, no previous value -> null
            Arguments.of(42, null), // Second insertion, previous value 42 -> expect 42
            Arguments.of(100, 42));
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh KeyMap instance.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test.
        map = null;
    }

    private static Stream<Arguments> providePutRootValueCases() {
        return Stream.of(// 1st call: map empty, put "newRoot" -> expect null
        Arguments.of("newRoot", "null"), // 2nd call: map already has "firstRoot", put "secondRoot" -> expect "firstRoot"
        Arguments.of("secondRoot", "\"firstRoot\""), // 3rd call: map has "secondRoot", put null -> expect "secondRoot"
        Arguments.of(null, "\"secondRoot\""));
    }

    private static Stream<Arguments> providePutRootValueNullWhenEmpty() {
        return Stream.of(Arguments.of(null, "null"));
    }

    @Test
    void putRootValueFirstTimeReturnsNull() {
        String previous = map.putRootValue("first");
        assertNull(previous, "First call should return null because there was no previous value");
        assertEquals("first", map.getRootValue(), "Root value should be the one just put");
    }

    @Test
    void putRootValueReplacesExistingValue() {
        map.putRootValue("initial");
        String previous = map.putRootValue("replacement");
        assertEquals("initial", previous, "Should return the previous root value");
        assertEquals("replacement", map.getRootValue(), "Root value should be updated to the new value");
    }

    @Test
    void putRootValueHandlesNullCorrectly() {
        map.putRootValue("nonNull");
        String previous = map.putRootValue(null);
        assertEquals("nonNull", previous, "Previous non‑null value should be returned");
        assertNull(map.getRootValue(), "Root value should now be null");
        String secondPrevious = map.putRootValue("newValue");
        assertNull(secondPrevious, "When previous value is null, putRootValue should return null");
        assertEquals("newValue", map.getRootValue(), "Root value should be updated to the new non‑null value");
    }

    @Test
    void putRootValueMultipleSequentialCalls() {
        assertNull(map.putRootValue("first"));
        assertEquals("first", map.putRootValue("second"));
        assertEquals("second", map.putRootValue(null));
        assertNull(map.putRootValue("third"));
        assertEquals("third", map.getRootValue());
    }

    // ---------- Group: putRootValue ----------
    @ParameterizedTest(name = "{index} => rootValue={0}, expected={1}")
    @MethodSource("providePutRootValueCases")
    void putRootValue_Group(String rootValue, String expected) {
        // Convert expected "null" literal to actual null reference
        String expectedValue = "null".equals(expected) ? null : expected.replaceAll("^\"|\"$", "");
        // If we expect a previous value, pre‑populate the map with it so that the
        // subsequent call can return it.
        if (expectedValue != null) {
            map.putRootValue(expectedValue);
        }
        String result = map.putRootValue(rootValue);
        assertEquals(expectedValue, result, () -> "putRootValue should return " + expectedValue + " when input is " + rootValue);
    }

    // ---------- Group: putRootValueNullWhenEmpty ----------
    @ParameterizedTest(name = "{index} => rootValue=null, expected=null")
    @MethodSource("providePutRootValueNullWhenEmpty")
    void putRootValueNullWhenEmpty_Group(String rootValue, String expected) {
        String result = map.putRootValue(rootValue);
        assertNull(result, "When map is empty and we put null, the method should return null");
        assertNull(map.getRootValue(), "Root value should be null after putting null into an empty map");
    }

    // ---------- Group: putRootValueAfterRemoveRootValue ----------
    @Test
    void putRootValueAfterRemoveRootValue_Group() {
        map.putRootValue("toBeRemoved");
        assertEquals("toBeRemoved", map.removeRootValue(), "removeRootValue should return the removed value");
        String result = map.putRootValue("newAfterRemove");
        assertNull(result, "After removal, putRootValue should behave as if no previous value existed");
        assertEquals("newAfterRemove", map.getRootValue(), "Root value should be the newly inserted one");
    }

    // ---------- Group: putRootValueUpdatesObservableState ----------
    @Test
    void putRootValueUpdatesObservableState_Group() {
        String result = map.putRootValue("observable");
        assertNull(result, "First insertion should return null");
        assertEquals("observable", map.getRootValue(), "Subsequent call to getRootValue() must reflect the value stored by putRootValue");
    }

    // ---------- Group: putRootValueSameValueRepeated ----------
    @Test
    void putRootValueSameValueRepeated_Group() {
        map.putRootValue("repeat");
        String previous = map.putRootValue("repeat");
        assertEquals("repeat", previous, "When the same value is put again, the previous identical value should be returned");
        assertEquals("repeat", map.getRootValue(), "Root value should remain the same after putting identical value");
    }
}
