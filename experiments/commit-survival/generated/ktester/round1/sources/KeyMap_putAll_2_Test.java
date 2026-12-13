package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_putAll_2_Test {

    private KeyMap<String> target;

    @BeforeEach
    void setupBeforeEach() {
        // Fresh target map for each test
        target = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        target = null;
    }

    @Test
    void putAll_withRegularMap_mergesEntries() {
        // given – a regular HashMap with simple KeyMap values
        Map<String, KeyMap<String>> source = new HashMap<>();
        KeyMap<String> value1 = new KeyMap<>();
        value1.putRootValue("value1");
        source.put("first", value1);
        KeyMap<String> value2 = new KeyMap<>();
        value2.putRootValue("value2");
        source.put("second", value2);
        // when – invoking putAll with a regular map
        target.putAll(source);
        // then – the entries are present in the target map
        assertEquals("value1", target.findRootValue("first"));
        assertEquals("value2", target.findRootValue("second"));
        // also ensure that the target map size reflects the two top‑level keys
        assertEquals(2, target.size());
    }

    @Test
    void putAll_withKeyMapInstance_deepMergesStructure() {
        // given – a source KeyMap that already contains a nested structure
        KeyMap<String> source = new KeyMap<>();
        source.findOrAdd("a", "b").putRootValue("nested");
        source.findOrAdd("c").putRootValue("single");
        // when – invoking putAll with a KeyMap instance
        target.putAll(source);
        // then – the whole structure is merged into the target
        assertEquals("nested", target.findRootValue("a.b"));
        assertEquals("single", target.findRootValue("c"));
        // The top‑level keys should be present
        assertTrue(target.containsKey("a"));
        assertTrue(target.containsKey("c"));
    }

    @Test
    void putAll_overwritesExistingKey_whenSameKeyProvided() {
        // given – target already contains a key with a root value
        target.findOrAdd("dup").putRootValue("original");
        // source map with the same top‑level key but different value
        Map<String, KeyMap<String>> source = new HashMap<>();
        KeyMap<String> newValue = new KeyMap<>();
        newValue.putRootValue("replaced");
        source.put("dup", newValue);
        // when
        target.putAll(source);
        // then – the value associated with the key is replaced
        assertEquals("replaced", target.findRootValue("dup"));
    }

    /**
     * Group: putAll_with_KeyMap_instance
     */
    @Test
    void putAll_withKeyMapInstance_shallowCopiesReferences() {
        // given – a source KeyMap with two entries, one null value
        KeyMap<String> source = new KeyMap<>();
        // non‑null nested map
        source.put("alpha", new KeyMap<>());
        // explicit null entry
        source.put("beta", null);
        // when – delegating to the KeyMap‑specific overload
        target.putAll(source);
        // then – size matches, reference equality for non‑null entry, null preserved
        assertEquals(2, target.size());
        assertSame(source.get("alpha"), target.get("alpha"));
        assertNull(target.get("beta"));
    }

    @Test
    void putAll_withKeyMapInstance_preservesNestedRootValue() {
        // given – a source KeyMap where a nested map holds a root value
        KeyMap<String> source = new KeyMap<>();
        source.put("x", new KeyMap<>());
        source.get("x").putRootValue("42");
        // when – putAll is called
        target.putAll(source);
        // then – the nested map is the same instance and its root value is visible
        assertEquals("42", target.get("x").getRootValue());
        assertSame(source.get("x"), target.get("x"));
    }

    /**
     * Group: putAll_with_regular_Map_instance
     */
    @Test
    void putAll_withRegularMap_shallowCopiesReferences() {
        // given – a plain HashMap with a null entry and a non‑null entry
        Map<String, KeyMap<String>> source = new HashMap<>();
        // non‑null nested map
        source.put("k1", new KeyMap<>());
        // null entry
        source.put("k2", null);
        // when – invoking putAll with a regular map
        target.putAll(source);
        // then – entries are copied shallowly
        assertEquals(2, target.size());
        assertSame(source.get("k1"), target.get("k1"));
        assertNull(target.get("k2"));
    }

    @Test
    void putAll_withRegularMap_preservesNestedRootValue() {
        // given – a regular map containing a nested KeyMap with a root value
        Map<String, KeyMap<String>> source = new HashMap<>();
        KeyMap<String> nested = new KeyMap<>();
        nested.putRootValue("99");
        source.put("nested", nested);
        // when – putAll is executed
        target.putAll(source);
        // then – the nested map is the same instance and its root value is accessible
        assertEquals("99", target.get("nested").getRootValue());
        assertSame(nested, target.get("nested"));
    }

    /**
     * Group: putAll_with_empty_map
     */
    @Test
    void putAll_withEmptyRegularMap_leavesTargetUnchanged() {
        // given – an empty HashMap
        Map<String, KeyMap<String>> source = new HashMap<>();
        // when
        target.putAll(source);
        // then
        assertEquals(0, target.size());
    }

    @Test
    void putAll_withEmptyKeyMap_leavesTargetUnchanged() {
        // given – an empty KeyMap
        KeyMap<String> source = new KeyMap<>();
        // when
        target.putAll(source);
        // then
        assertEquals(0, target.size());
    }

    /**
     * Group: putAll_with_null_argument
     */
    @Test
    void putAll_withNullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> target.putAll(null));
    }

    /**
     * Group: putAll_with_null_key_and_null_value
     */
    @Test
    void putAll_withNullKeyAndNullValue_fromRegularMap() {
        // given – a map containing a single null key/value pair
        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put(null, null);
        // when
        target.putAll(source);
        // then – map contains exactly that entry
        assertEquals(1, target.size());
        assertTrue(target.containsKey(null));
        assertNull(target.get(null));
    }

    @Test
    void putAll_withNullKeyAndNullValue_fromKeyMap() {
        // given – a KeyMap containing a null key/value pair
        KeyMap<String> source = new KeyMap<>();
        source.put(null, null);
        // when
        target.putAll(source);
        // then – map contains exactly that entry
        assertEquals(1, target.size());
        assertTrue(target.containsKey(null));
        assertNull(target.get(null));
    }

    /**
     * Group: putAll_self_reference
     */
    @Test
    void putAll_selfReferenceKeyMap_throwsConcurrentModificationException() {
        // given – a KeyMap that will be used as both source and target
        KeyMap<String> self = new KeyMap<>();
        self.put("key", new KeyMap<>());
        // when / then – expect CME because HashMap's iterator is fail‑fast
        assertThrows(ConcurrentModificationException.class, () -> self.putAll(self));
    }

    @Test
    void putAll_selfReferenceViaMapInterface_throwsConcurrentModificationException() {
        // given – a KeyMap referenced through the Map interface
        KeyMap<String> self = new KeyMap<>();
        self.put("k", new KeyMap<>());
        // up‑cast
        Map<String, KeyMap<String>> asMap = self;
        // when / then – the same CME should be thrown
        assertThrows(ConcurrentModificationException.class, () -> self.putAll(asMap));
    }
}
