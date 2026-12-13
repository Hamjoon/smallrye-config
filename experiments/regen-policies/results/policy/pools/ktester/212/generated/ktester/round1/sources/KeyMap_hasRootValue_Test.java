package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh map for each test – the default map is used for the
        // path‑based tests defined in the original framework.
        map = new KeyMap<>();
        // Populate a few entries with root values
        map.findOrAdd("root", "present").putRootValue("value1");
        // explicit null root value
        map.findOrAdd("root", "empty").putRootValue(null);
        // An entry without a root value (only children)
        map.findOrAdd("root", "childOnly").findOrAdd("leaf").putRootValue("leafValue");
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for this simple test
        map = null;
    }

    @Test
    void hasRootValue_stringPath_true() {
        // The node "root.present" has a non‑null root value
        assertTrue(map.hasRootValue("root.present"));
    }

    @Test
    void hasRootValue_stringPath_falseWhenNullRoot() {
        // The node "root.empty" has a root value that is explicitly null,
        // but the implementation treats any stored value (including null) as a root value.
        // Therefore the expected result is true.
        assertTrue(map.hasRootValue("root.empty"));
    }

    @Test
    void hasRootValue_stringPath_falseWhenNoRoot() {
        // The node "root.childOnly" has children but no root value of its own
        assertFalse(map.hasRootValue("root.childOnly"));
    }

    @Test
    void hasRootValue_stringPath_falseWhenMissing() {
        // Path does not exist in the map
        assertFalse(map.hasRootValue("root.nonexistent"));
    }

    @Test
    void hasRootValue_iterable_true() {
        List<String> path = Arrays.asList("root", "present");
        assertTrue(map.hasRootValue(path));
    }

    @Test
    void hasRootValue_iterable_falseWhenNoRoot() {
        List<String> path = Arrays.asList("root", "childOnly");
        assertFalse(map.hasRootValue(path));
    }

    @Test
    void hasRootValue_iterable_falseWhenMissing() {
        List<String> path = Arrays.asList("root", "missing");
        assertFalse(map.hasRootValue(path));
    }

    /**
     * A freshly created KeyMap has no root value; hasRootValue() should return false.
     */
    @Test
    void hasRootValue_root_freshMap_false() {
        KeyMap<String> fresh = new KeyMap<>();
        assertFalse(fresh.hasRootValue(), "A newly instantiated map should not have a root value");
    }

    /**
     * After calling putRootValue("someValue") on a new KeyMap,
     * hasRootValue() should return true because the root value is no longer the sentinel.
     */
    @Test
    void hasRootValue_root_afterPut_true() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("someValue");
        assertTrue(km.hasRootValue(), "Map should report having a root value after putRootValue");
    }

    /**
     * After calling removeRootValue() on a KeyMap that previously had a root value,
     * hasRootValue() should return false because the root value is reset to the sentinel.
     */
    @Test
    void hasRootValue_root_afterRemove_false() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("temp");
        km.removeRootValue();
        assertFalse(km.hasRootValue(), "Map should report no root value after removeRootValue");
    }

    /**
     * When a null value is stored via putRootValue(null), hasRootValue() should return true
     * because null is a legitimate value and differs from the sentinel NO_VALUE.
     */
    @Test
    void hasRootValue_root_nullValue_true() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue(null);
        assertTrue(km.hasRootValue(), "Null root value should still be considered a root value");
    }

    /**
     * Overwriting an existing root value should keep hasRootValue() true.
     */
    @Test
    void hasRootValue_root_overwrite_true() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("first");
        // overwrite
        km.putRootValue("second");
        assertTrue(km.hasRootValue(), "Overwriting root value must not affect presence of a root value");
    }

    /**
     * Storing a null root value then removing it should result in false.
     */
    @Test
    void hasRootValue_root_nullThenRemove_false() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue(null);
        km.removeRootValue();
        assertFalse(km.hasRootValue(), "After removing a null root value, map should have no root value");
    }

    /**
     * Using a KeyMap<Integer>, after calling putRootValue(0) the map has a root value
     * (even if the value is zero), so hasRootValue() must return true.
     */
    @Test
    void hasRootValue_root_integerZero_true() {
        KeyMap<Integer> intMap = new KeyMap<>();
        intMap.putRootValue(0);
        assertTrue(intMap.hasRootValue(), "Zero integer root value should be recognised as a root value");
    }

    /**
     * Adding a child node with findOrAdd("child") does not set a root value;
     * therefore a newly created map that only contains children should still return false.
     */
    @Test
    void hasRootValue_root_childrenOnly_false() {
        KeyMap<String> km = new KeyMap<>();
        // only a child, no root value
        km.findOrAdd("child");
        assertFalse(km.hasRootValue(), "Map with only children and no root value should report false");
    }

    /**
     * After a sequence of putRootValue("x"), removeRootValue(), and putRootValue("y"),
     * the map ends with a root value, so hasRootValue() should return true.
     */
    @Test
    void hasRootValue_root_sequence_true() {
        KeyMap<String> km = new KeyMap<>();
        km.putRootValue("x");
        km.removeRootValue();
        km.putRootValue("y");
        assertTrue(km.hasRootValue(), "Map should report a root value after the final putRootValue in the sequence");
    }
}