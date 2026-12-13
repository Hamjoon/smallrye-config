package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.AbstractMap;
import java.util.Collections;
import java.util.Iterator;
import java.util.Set;
import java.util.stream.IntStream;
import java.util.AbstractSet;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_2_Test {

    @Test
    void putAll_WithKeyMapArgument_MergesEntries() {
        // source map with a few hierarchical entries
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a").putRootValue("valueA");
        source.findOrAdd("b.c").putRootValue("valueB");
        source.findOrAdd("d.*").putRootValue("wildcard");
        // target map initially empty
        KeyMap<String> target = new KeyMap<>();
        // invoke the method under test
        target.putAll(source);
        // assertions – the target should now contain the same hierarchical data
        assertEquals("valueA", target.findRootValue("a"));
        assertEquals("valueB", target.findRootValue("b.c"));
        assertEquals("wildcard", target.findRootValue("d.anyKey"));
        // ensure that the source map is unchanged (defensive copy semantics)
        assertEquals("valueA", source.findRootValue("a"));
        assertEquals("valueB", source.findRootValue("b.c"));
        assertEquals("wildcard", source.findRootValue("d.anyKey"));
    }

    @Test
    void putAll_WithRegularMapArgument_AddsEntries() {
        // Build a regular map where each value is a KeyMap containing a root value
        Map<String, KeyMap<String>> regularMap = new HashMap<>();
        KeyMap<String> valueMapX = new KeyMap<>();
        valueMapX.putRootValue("valueX");
        regularMap.put("x", valueMapX);
        KeyMap<String> valueMapY = new KeyMap<>();
        valueMapY.findOrAdd("y.sub").putRootValue("valueYsub");
        regularMap.put("y", valueMapY);
        // Target KeyMap that will receive the entries
        KeyMap<String> target = new KeyMap<>();
        // invoke the method under test
        target.putAll(regularMap);
        // Assertions – the entries should be present in the target map
        assertEquals("valueX", target.findRootValue("x"));
        assertEquals("valueYsub", target.findRootValue("y.sub"));
        // The regular map itself must stay untouched
        assertEquals("valueX", regularMap.get("x").findRootValue(""));
        assertEquals("valueYsub", regularMap.get("y").findRootValue("sub"));
    }

    @Test
    void putAll_WithEmptyKeyMap_NoChange() {
        KeyMap<String> emptySource = new KeyMap<>();
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("existing").putRootValue("present");
        target.putAll(emptySource);
        assertEquals("present", target.findRootValue("existing"));
        assertNull(target.findRootValue("nonexistent"));
    }

    @Test
    void putAll_WithEmptyRegularMap_NoChange() {
        Map<String, KeyMap<String>> emptyMap = new HashMap<>();
        KeyMap<String> target = new KeyMap<>();
        target.findOrAdd("existing").putRootValue("present");
        target.putAll(emptyMap);
        assertEquals("present", target.findRootValue("existing"));
        assertNull(target.findRootValue("nonexistent"));
    }

    @Test
    void putAll_WithKeyMapArgument_NullArgument_ThrowsNPE() {
        KeyMap<String> target = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> target.putAll((Map<String, KeyMap<String>>) null));
    }

    @Test
    void putAll_WithKeyMapArgument_OverwriteExistingKeys() {
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> originalNested = new KeyMap<>();
        originalNested.putRootValue("original");
        target.put("a", originalNested);
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> newNested = new KeyMap<>();
        newNested.putRootValue("new");
        source.put("a", newNested);
        source.put("c", new KeyMap<>());
        target.putAll(source);
        assertSame(newNested, target.get("a"));
        assertNotNull(target.get("c"));
        assertNotSame(originalNested, target.get("a"));
    }

    @Test
    void putAll_WithKeyMapArgument_NullKeyHandled() {
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> valueForNull = new KeyMap<>();
        valueForNull.putRootValue("nullKeyValue");
        source.put(null, valueForNull);
        source.put("z", new KeyMap<>());
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertSame(valueForNull, target.get(null));
        assertNotNull(target.get("z"));
    }

    @Test
    void putAll_WithKeyMapArgument_SelfReferential() {
        KeyMap<String> source = new KeyMap<>();
        source.put("self", source);
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertSame(source, target.get("self"));
    }

    @Test
    void putAll_WithRegularMapArgument_OverwriteExistingKeys() {
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> originalNested = new KeyMap<>();
        originalNested.putRootValue("original");
        target.put("a", originalNested);
        Map<String, KeyMap<String>> source = new HashMap<>();
        KeyMap<String> newNested = new KeyMap<>();
        newNested.putRootValue("new");
        source.put("a", newNested);
        source.put("d", new KeyMap<>());
        target.putAll(source);
        assertSame(newNested, target.get("a"));
        assertNotNull(target.get("d"));
        assertNotSame(originalNested, target.get("a"));
    }

    @Test
    void putAll_WithRegularMapArgument_NullKeyHandled() {
        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put(null, null);
        source.put("y", new KeyMap<>());
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertTrue(target.containsKey(null));
        assertNull(target.get(null));
        assertNotNull(target.get("y"));
    }

    @Test
    void putAll_WithRegularMapArgument_NullValueHandled() {
        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put("nullValue", null);
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertTrue(target.containsKey("nullValue"));
        assertNull(target.get("nullValue"));
    }

    @Test
    void putAll_WithRegularMapArgument_UnmodifiableMap() {
        Map<String, KeyMap<String>> mutable = new HashMap<>();
        mutable.put("u1", new KeyMap<>());
        mutable.put("u2", new KeyMap<>());
        Map<String, KeyMap<String>> unmodifiable = Collections.unmodifiableMap(mutable);
        KeyMap<String> target = new KeyMap<>();
        target.putAll(unmodifiable);
        assertTrue(target.containsKey("u1"));
        assertTrue(target.containsKey("u2"));
    }

    @Test
    void putAll_WithRegularMapArgument_LargeMap() {
        Map<String, KeyMap<String>> source = new HashMap<>();
        IntStream.range(0, 1000).forEach(i -> source.put("k" + i, new KeyMap<>()));
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertEquals(1000, target.size());
        assertNotNull(target.get("k0"));
        assertNotNull(target.get("k499"));
        assertNotNull(target.get("k999"));
    }

    @Test
    void putAll_WithRegularMapArgument_EmptyStringKey() {
        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put("", new KeyMap<>());
        KeyMap<String> target = new KeyMap<>();
        target.putAll(source);
        assertTrue(target.containsKey(""));
        assertNotNull(target.get(""));
    }

    @Test
    void putAll_WithRegularMapArgument_SourceThrowsDuringIteration() {
        Map<String, KeyMap<String>> source = new AbstractMap<String, KeyMap<String>>() {

            @Override
            public Set<Entry<String, KeyMap<String>>> entrySet() {
                // The iterator will throw an IllegalStateException when the putAll method tries to iterate.
                return new AbstractSet<Entry<String, KeyMap<String>>>() {

                    @Override
                    public Iterator<Entry<String, KeyMap<String>>> iterator() {
                        throw new IllegalStateException("Iteration not allowed");
                    }

                    @Override
                    public int size() {
                        // size is irrelevant; iterator throws before any use.
                        return 1;
                    }
                };
            }

            @Override
            public KeyMap<String> get(Object key) {
                return null;
            }

            @Override
            public KeyMap<String> put(String key, KeyMap<String> value) {
                return null;
            }
        };
        KeyMap<String> target = new KeyMap<>();
        assertThrows(IllegalStateException.class, () -> target.putAll(source));
    }

    @Test
    void putAll_WithRegularMapArgument_NullArgument_ThrowsNPE() {
        KeyMap<String> target = new KeyMap<>();
        assertThrows(NullPointerException.class, () -> target.putAll((Map<String, KeyMap<String>>) null));
    }
}
