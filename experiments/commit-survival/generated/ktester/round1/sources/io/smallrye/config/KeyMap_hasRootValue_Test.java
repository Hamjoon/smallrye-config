package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.function.Supplier;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_hasRootValue_Test {

    @Test
    void hasRootValue_withoutRootValue_returnsFalse() {
        KeyMap<String> map = new KeyMap<>();
        assertFalse(map.hasRootValue(), "A freshly created map must not have a root value");
    }

    @Test
    void hasRootValue_withRootValue_returnsTrue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("value");
        assertTrue(map.hasRootValue(), "Map should report true after a root value is set");
    }

    @Test
    void hasRootValue_onNestedNode_withoutRootValue_returnsFalse() {
        KeyMap<String> root = new KeyMap<>();
        // create a nested node but do not assign a root value to it
        KeyMap<String> child = root.findOrAdd("parent").findOrAdd("child");
        assertFalse(child.hasRootValue(), "Nested node without a root value must return false");
    }

    @Test
    void hasRootValue_onNestedNode_withRootValue_returnsTrue() {
        KeyMap<String> root = new KeyMap<>();
        // assign a root value to a nested node
        KeyMap<String> child = root.findOrAdd("parent").findOrAdd("child");
        child.putRootValue("nested");
        assertTrue(child.hasRootValue(), "Nested node with a root value must return true");
    }

    @Test
    void hasRootValue_viaStringPath() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("a", "b", "c").putRootValue("deep");
        assertTrue(map.hasRootValue("a.b.c"), "hasRootValue(String) should be true for a path that has a root value");
        assertFalse(map.hasRootValue("a.b"), "hasRootValue(String) should be false for a path without a root value");
    }

    @Test
    void hasRootValue_viaIterablePath() {
        KeyMap<String> map = new KeyMap<>();
        map.findOrAdd("x", "y").putRootValue("value");
        List<String> present = List.of("x", "y");
        List<String> absent = List.of("x", "z");
        assertTrue(map.hasRootValue(present), "hasRootValue(Iterable) should be true when the iterable resolves to a node with a root value");
        assertFalse(map.hasRootValue(absent), "hasRootValue(Iterable) should be false when the iterable resolves to a node without a root value");
    }

    @Test
    void hasRootValue_afterSettingNonNullRootValue_returnsTrue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("value");
        assertTrue(map.hasRootValue(), "Calling putRootValue(\"value\") must make hasRootValue() true");
    }

    @Test
    void hasRootValue_afterSettingNullRootValue_returnsTrue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "putRootValue(null) replaces the sentinel with null – still true");
    }

    @Test
    void hasRootValue_afterRemovingRootValue_returnsFalse() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("something");
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "removeRootValue() should reset to the sentinel, yielding false");
    }

    @Test
    void hasRootValue_whenReplacingExistingRootValue_staysTrue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("first");
        // overwrite
        map.putRootValue("second");
        assertTrue(map.hasRootValue(), "Overwriting the root value must still report true");
    }

    @Test
    void hasRootValue_isolationBetweenInstances() {
        KeyMap<String> first = new KeyMap<>();
        KeyMap<String> second = new KeyMap<>();
        // both start with no root value
        assertFalse(first.hasRootValue(), "First map initially false");
        assertFalse(second.hasRootValue(), "Second map initially false");
        // set only on the first
        first.putRootValue("only-first");
        assertTrue(first.hasRootValue(), "First map after putRootValue should be true");
        assertFalse(second.hasRootValue(), "Second map must remain false");
    }

    @Test
    void getOrComputeRootValue_withNonNullSupplier_makesHasRootValueTrue() {
        KeyMap<String> map = new KeyMap<>();
        Supplier<String> supplier = () -> "computed";
        map.getOrComputeRootValue(supplier);
        assertTrue(map.hasRootValue(), "Non‑null supplier should store a value and make hasRootValue() true");
    }

    @Test
    void getOrComputeRootValue_withNullSupplier_makesHasRootValueTrue() {
        KeyMap<String> map = new KeyMap<>();
        Supplier<String> supplier = () -> null;
        map.getOrComputeRootValue(supplier);
        assertTrue(map.hasRootValue(), "Null supplier still stores a value (different from sentinel)");
    }

    @Test
    void removeRootValue_multipleCalls_behaveIdempotently() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("temp");
        // first removal – should clear
        map.removeRootValue();
        // second removal – no effect
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "After two removals the map must report false");
    }

    @Test
    void removeRootValue_afterSettingNullRootValue_returnsFalse() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue(null);
        assertTrue(map.hasRootValue(), "Null root value makes hasRootValue true");
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "Removing a null root value must revert to sentinel (false)");
    }

    @Test
    void removeRootValue_onNeverSetMap_returnsFalse() {
        KeyMap<String> map = new KeyMap<>();
        // nothing set
        map.removeRootValue();
        assertFalse(map.hasRootValue(), "Calling removeRootValue on a fresh map must leave it false");
    }

    @Test
    void putRootValue_sameValueRepeatedly_staysTrue() {
        KeyMap<String> map = new KeyMap<>();
        map.putRootValue("same");
        map.putRootValue("same");
        map.putRootValue("same");
        assertTrue(map.hasRootValue(), "Repeated puts of the same value must keep hasRootValue true");
    }
}