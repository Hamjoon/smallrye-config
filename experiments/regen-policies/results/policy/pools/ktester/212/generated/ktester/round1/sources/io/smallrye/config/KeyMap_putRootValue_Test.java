package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_putRootValue_Test {

    /**
     * The map used in each test case.
     */
    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh map for every test to avoid cross‑test interference.
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC in long test suites.
        map = null;
    }

    private static Stream<Arguments> initialNoValueProvider() {
        // The JSON case uses the literal string "first"
        return Stream.of(Arguments.of("first", null));
    }

    private static Stream<Arguments> overwriteExistingProvider() {
        // JSON expects old value "first" when new is "second"
        return Stream.of(Arguments.of("second", "first"));
    }

    @Test
    void putRootValueWhenNoPreviousValue_returnsNullAndStoresValue() {
        // GIVEN – an empty KeyMap (created in @BeforeEach)
        // WHEN
        String previous = map.putRootValue("first");
        // THEN
        assertNull(previous, "Expected null because there was no previous root value");
        assertEquals("first", map.getRootValue(), "The new root value should be stored and retrievable via getRootValue()");
    }

    @Test
    void putRootValueWhenPreviousValueExists_returnsOldValueAndUpdatesRoot() {
        // GIVEN
        map.putRootValue("initial");
        // WHEN
        String previous = map.putRootValue("updated");
        // THEN
        assertEquals("initial", previous, "The method should return the previous root value when it exists");
        assertEquals("updated", map.getRootValue(), "The root value should be updated to the newly supplied value");
    }

    @Test
    void putRootValueOnNestedKeyMap_isIndependentFromParent() {
        // GIVEN – a parent map with its own root value
        map.putRootValue("parentRoot");
        // Create a child node via findOrAdd and set its root value
        KeyMap<String> child = map.findOrAdd("child");
        child.putRootValue("childRoot");
        // WHEN – retrieve values from both maps
        String parentRoot = map.getRootValue();
        String childRoot = child.getRootValue();
        // THEN – each map holds its own root value
        assertEquals("parentRoot", parentRoot, "Parent map should retain its own root value");
        assertEquals("childRoot", childRoot, "Child map should retain its own root value");
    }

    @Test
    void putRootValueIsVisibleThroughFindRootValue() {
        // GIVEN – a map with a root value stored at a specific path
        map.findOrAdd("config", "service").putRootValue("enabled");
        // WHEN – we look up the value using the public findRootValue API
        String found = map.findRootValue("config.service");
        // THEN – the value matches what was put via putRootValue
        assertEquals("enabled", found, "findRootValue should locate the value stored with putRootValue at the same path");
    }

    @Test
    void putRootValueReplacesExistingValueAndFindRootValueReflectsChange() {
        // GIVEN – an existing value at a path
        map.findOrAdd("a", "b").putRootValue("old");
        assertEquals("old", map.findRootValue("a.b"));
        // WHEN – we replace it
        KeyMap<String> node = map.findOrAdd("a", "b");
        String previous = node.putRootValue("new");
        // THEN – previous value is returned and lookup sees the new value
        assertEquals("old", previous, "Previous value should be returned");
        assertEquals("new", map.findRootValue("a.b"), "findRootValue should reflect the updated root value");
    }

    /**
     * Group: putRootValue_initialNoValue
     * <p>
     * When the map has never had a root value (the internal sentinel {@code NO_VALUE}
     * is present), {@code putRootValue} should store the supplied value and return {@code null}.
     */
    @ParameterizedTest(name = "[{index}] rootValue={0}")
    @MethodSource("initialNoValueProvider")
    void putRootValue_initialNoValue(String rootValue, String expectedReturn) {
        // WHEN
        String previous = map.putRootValue(rootValue);
        // THEN
        assertEquals(expectedReturn, previous, "Expected return value does not match when inserting the first root value");
        assertEquals(rootValue, map.getRootValue(), "The root value stored in the map should match the supplied value");
        assertTrue(map.hasRootValue(), "hasRootValue() must be true after a value (including null) has been stored");
    }

    /**
     * Group: putRootValue_overwriteExisting
     * <p>
     * After a previous call to {@code putRootValue("first")}, a second call with a new
     * value should replace the stored root value and return the previous value.
     */
    @ParameterizedTest(name = "[{index}] newRoot={0} expectedOld={1}")
    @MethodSource("overwriteExistingProvider")
    void putRootValue_overwriteExisting(String newRoot, String expectedOld) {
        // GIVEN – a pre‑existing root value
        map.putRootValue("first");
        // WHEN
        String previous = map.putRootValue(newRoot);
        // THEN
        assertEquals(expectedOld, previous, "The method should return the previous root value when overwriting");
        assertEquals(newRoot, map.getRootValue(), "The new root value must replace the old one");
    }

    /**
     * Group: putRootValue_setNullWhenNoValue
     * <p>
     * If the map has no root value yet, putting {@code null} should store {@code null}
     * as the root value and return {@code null} (the sentinel is treated as “no previous value”).
     */
    @Test
    void putRootValue_setNullWhenNoValue() {
        // WHEN
        String previous = map.putRootValue(null);
        // THEN
        assertNull(previous, "When no previous value existed, the return should be null");
        assertNull(map.getRootValue(), "The stored root value should be null");
        assertTrue(map.hasRootValue(), "hasRootValue() must be true after a null value has been explicitly stored");
    }

    /**
     * Group: putRootValue_setNullWhenExisting
     * <p>
     * When a non‑null root value ("existing") is already present, calling {@code putRootValue(null)}
     * should replace it with {@code null} and return the previous non‑null value.
     */
    @Test
    void putRootValue_setNullWhenExisting() {
        // GIVEN – a non‑null root value already stored
        map.putRootValue("existing");
        // WHEN
        String previous = map.putRootValue(null);
        // THEN
        assertEquals("existing", previous, "The previous non‑null value must be returned when overwriting with null");
        assertNull(map.getRootValue(), "The new root value should be null after the overwrite");
        assertTrue(map.hasRootValue(), "hasRootValue() stays true because a value (null) is now explicitly stored");
    }

    /**
     * Group: putRootValue_multipleCallsSequence
     * <p>
     * Executes a series of {@code putRootValue} calls and checks that each call returns
     * the value that was stored by the preceding call.
     */
    @Test
    void putRootValue_multipleCallsSequence() {
        // First call – map has no root value yet
        String ret1 = map.putRootValue("a");
        assertNull(ret1, "First call should return null because there was no previous value");
        assertEquals("a", map.getRootValue());
        // Second call – previous value is "a"
        String ret2 = map.putRootValue("b");
        assertEquals("a", ret2, "Second call should return the value from the first call");
        assertEquals("b", map.getRootValue());
        // Third call – previous value is "b"
        String ret3 = map.putRootValue("c");
        assertEquals("b", ret3, "Third call should return the value from the second call");
        assertEquals("c", map.getRootValue());
        // Verify that hasRootValue stays true throughout
        assertTrue(map.hasRootValue(), "hasRootValue() must be true after a series of updates");
    }

    @Test
    void hasRootValue_isFalseBeforeAnyPut() {
        assertFalse(map.hasRootValue(), "A freshly created KeyMap must report no root value before any putRootValue call");
    }

    @Test
    void getRootValue_returnsNullWhenNeverSet() {
        assertNull(map.getRootValue(), "getRootValue() should return null when the sentinel NO_VALUE is still present");
    }
}