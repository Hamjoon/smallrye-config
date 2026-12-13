package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not required for this test but kept as per template
@ExtendWith(MockitoExtension.class)
class KeyMap_getRootValueOrDefault_Test {

    @Test
    void shouldReturnRootValueWhenItIsPresent() {
        // given
        KeyMap<String> map = new KeyMap<>();
        String expected = "actualRootValue";
        map.putRootValue(expected);
        // when
        String result = map.getRootValueOrDefault("defaultValue");
        // then
        assertEquals(expected, result, "The method must return the stored root value when present");
    }

    @Test
    void shouldReturnProvidedDefaultWhenRootValueIsAbsent() {
        // given
        KeyMap<String> map = new KeyMap<>();
        String defaultVal = "fallback";
        // when
        String result = map.getRootValueOrDefault(defaultVal);
        // then
        assertEquals(defaultVal, result, "The method must return the supplied default when no root value exists");
    }

    @Test
    void getRootValueShouldReturnNullWhenRootValueIsAbsent() {
        // given
        KeyMap<String> map = new KeyMap<>();
        // when
        // internally calls getRootValueOrDefault(null)
        String result = map.getRootValue();
        // then
        assertNull(result, "getRootValue should return null when no root value has been set");
    }

    @Test
    void getRootValueOrDefaultShouldHandleNullDefaultGracefully() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        // when
        Integer result = map.getRootValueOrDefault(null);
        // then
        assertNull(result, "When both root value and default are null the method should return null");
    }

    @Test
    void shouldWorkWithDifferentValueTypes() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(42);
        // when
        Integer result = map.getRootValueOrDefault(0);
        // then
        assertEquals(42, result);
    }

    @Test
    void shouldReturnNullWhenRootValueExplicitlySetToNull() {
        // given
        KeyMap<String> map = new KeyMap<>();
        // explicit null root value
        map.putRootValue(null);
        // when
        String result = map.getRootValueOrDefault("fallback");
        // then
        assertNull(result, "When root value is explicitly null the method must return null, not the default");
    }

    @Test
    void shouldReturnDefaultAfterRemoveRootValue() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("toBeRemoved");
        // resets to sentinel NO_VALUE
        map.removeRootValue();
        // when
        String result = map.getRootValueOrDefault("defaultAfterRemove");
        // then
        assertEquals("defaultAfterRemove", result, "After removeRootValue() the method should fall back to the supplied default");
    }

    @Test
    void shouldReturnNullWhenDefaultIsNullAndNoRootValue() {
        // given
        KeyMap<String> map = new KeyMap<>();
        // when
        String result = map.getRootValueOrDefault(null);
        // then
        assertNull(result, "When there is no root value and the caller supplies null, the method must return null");
    }

    @Test
    void shouldReturnStoredWhenDefaultIsNull() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("storedValue");
        // when
        String result = map.getRootValueOrDefault(null);
        // then
        assertEquals("storedValue", result, "When a non‑null root value exists, it must be returned even if the default is null");
    }

    @Test
    void shouldReturnSameListInstance() {
        // given
        List<String> list = new ArrayList<>();
        list.add("elem");
        KeyMap<List<String>> map = new KeyMap<>();
        map.putRootValue(list);
        // when
        List<String> result = map.getRootValueOrDefault(new ArrayList<>());
        // then
        assertSame(list, result, "The method must return the exact same mutable List instance that was stored");
    }

    @Test
    void shouldBeIdempotentWhenCalledMultipleTimes() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("firstCall");
        // when
        String first = map.getRootValueOrDefault("ignored");
        String second = map.getRootValueOrDefault("ignored");
        // then
        assertEquals("firstCall", first);
        assertEquals("firstCall", second);
        assertSame(first, second, "Repeated calls must return the same object reference");
    }

    @Test
    void shouldReturnLatestRootValueAfterUpdate() {
        // given
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("firstValue");
        // overwrite
        map.putRootValue("secondValue");
        // when
        String result = map.getRootValueOrDefault("newDefault");
        // then
        assertEquals("secondValue", result, "The method must reflect the most recent root value, ignoring the supplied default");
    }

    @Test
    void shouldHandleIntegerRootValue() {
        // given
        KeyMap<Integer> map = new KeyMap<>();
        map.putRootValue(123);
        // when
        Integer result = map.getRootValueOrDefault(0);
        // then
        assertEquals(123, result, "When the stored root value is an Integer, it should be returned correctly");
    }

    @Test
    void shouldThrowClassCastExceptionWhenRawTypeMismatch() {
        // given: a raw KeyMap where a String is stored as root value
        @SuppressWarnings("rawtypes")
        KeyMap rawMap = new KeyMap();
        rawMap.putRootValue("notAnInteger");
        // Cast to a typed instance (simulating unsafe usage)
        @SuppressWarnings("unchecked")
        KeyMap<Integer> typedMap = (KeyMap<Integer>) rawMap;
        // when / then
        assertThrows(ClassCastException.class, () -> typedMap.getRootValueOrDefault(0), "A ClassCastException is expected when the stored root value cannot be cast to the generic type");
    }
}