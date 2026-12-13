package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

class KeyMap_getRootValueOrDefault_Test {

    private KeyMap<String> stringMap;

    private KeyMap<Integer> intMap;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instances for each test to avoid cross‑test contamination
        stringMap = new KeyMap<>();
        intMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear references (not strictly required but keeps the pattern)
        stringMap = null;
        intMap = null;
    }

    static Stream<Arguments> absentRootValueProvider() {
        return Stream.of(Arguments.of("fallback", "fallback"), Arguments.of(null, null));
    }

    static Stream<Arguments> presentRootValueStringProvider() {
        return Stream.of(// root value differs from default
        Arguments.of("root", "fallback", "root"), // root value equals default (still returns the stored value)
        Arguments.of("same", "same", "same"));
    }

    static Stream<Arguments> presentRootValueIntegerProvider() {
        return Stream.of(Arguments.of(42, 0, 42));
    }

    static Stream<Arguments> nullRootValueProvider() {
        return Stream.of(Arguments.of("fallback"));
    }

    static Stream<Arguments> removedRootValueProvider() {
        return Stream.of(Arguments.of("fallback", "fallback"), Arguments.of(null, null));
    }

    @Test
    void getRootValueOrDefault_returnsRootValueWhenPresent() {
        stringMap.putRootValue("actual");
        assertEquals("actual", stringMap.getRootValueOrDefault("default"), "Should return the stored root value, not the default");
    }

    @Test
    void getRootValueOrDefault_returnsDefaultWhenNoRootValue() {
        // No root value has been set – internal sentinel NO_VALUE is still present
        assertEquals("default", stringMap.getRootValueOrDefault("default"), "Should return the supplied default when no root value exists");
    }

    @Test
    void getRootValueOrDefault_returnsNullWhenRootValueIsNull() {
        // Explicitly store a null root value
        stringMap.putRootValue(null);
        assertNull(stringMap.getRootValueOrDefault("default"), "Should return the stored null root value, not the default");
    }

    @Test
    void getRootValueOrDefault_allowsNullDefault() {
        // No root value set and default is null
        assertNull(stringMap.getRootValueOrDefault(null), "Should return null when both root value and default are null");
    }

    @Test
    void getRootValueOrDefault_worksWithDifferentGenericTypes() {
        intMap.putRootValue(42);
        assertEquals(Integer.valueOf(42), intMap.getRootValueOrDefault(0), "Generic handling should return the stored Integer value");
    }

    @Test
    void getRootValueOrDefault_defaultIsReturnedUnmodified() {
        // Use a KeyMap with Object generic type so we can pass any Object as default
        KeyMap<Object> objectMap = new KeyMap<>();
        Object customDefault = new Object();
        // No root value set, ensure the exact same object instance is returned
        assertSame(customDefault, objectMap.getRootValueOrDefault(customDefault), "The default object should be returned unchanged when no root value exists");
    }

    /**
     * Group: Root value absent (default sentinel NO_VALUE)
     */
    @ParameterizedTest(name = "[{index}] default={0} → expected={1}")
    @MethodSource("absentRootValueProvider")
    void getRootValueOrDefault_rootAbsent(String defaultVal, String expected) {
        // No root value is set – the map contains the internal NO_VALUE sentinel.
        assertEquals(expected, stringMap.getRootValueOrDefault(defaultVal));
    }

    /**
     * Group: Root value present (non‑sentinel) – returns stored value (String)
     */
    @ParameterizedTest(name = "[{index}] root={0}, default={1} → expected={2}")
    @MethodSource("presentRootValueStringProvider")
    void getRootValueOrDefault_rootPresentString(String rootVal, String defaultVal, String expected) {
        stringMap.putRootValue(rootVal);
        assertEquals(expected, stringMap.getRootValueOrDefault(defaultVal));
    }

    /**
     * Group: Root value present (non‑sentinel) – returns stored value (Integer)
     */
    @ParameterizedTest(name = "[{index}] root={0}, default={1} → expected={2}")
    @MethodSource("presentRootValueIntegerProvider")
    void getRootValueOrDefault_rootPresentInteger(Integer rootVal, Integer defaultVal, Integer expected) {
        intMap.putRootValue(rootVal);
        assertEquals(expected, intMap.getRootValueOrDefault(defaultVal));
    }

    /**
     * Group: Root value present as null – null overrides default
     */
    @ParameterizedTest(name = "[{index}] default={0} → expected=null")
    @MethodSource("nullRootValueProvider")
    void getRootValueOrDefault_rootNullOverridesDefault(String defaultVal) {
        stringMap.putRootValue(null);
        assertNull(stringMap.getRootValueOrDefault(defaultVal));
    }

    /**
     * Group: Root value removed – falls back to default
     */
    @ParameterizedTest(name = "[{index}] default={0} → expected={1}")
    @MethodSource("removedRootValueProvider")
    void getRootValueOrDefault_rootRemoved(String defaultVal, String expected) {
        // Add a temporary root value, then remove it to restore the sentinel state.
        stringMap.putRootValue("temp");
        stringMap.removeRootValue();
        assertEquals(expected, stringMap.getRootValueOrDefault(defaultVal));
    }
}
