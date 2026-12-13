package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.AbstractMap;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.HashSet;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_entrySet_Test {

    private Map<String, ConfigValue> delegate;

    private ConfigValueMapView view;

    private Set<Map.Entry<String, String>> entrySet;

    @BeforeEach
    void setupBeforeEach() {
        // Build a delegate map with three distinct cases:
        // 1. A ConfigValue that has a concrete String value.
        // 2. A ConfigValue that has no value (null).
        // 3. A null ConfigValue (the map entry itself is null).
        delegate = new HashMap<>();
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        delegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").// value is null
        build());
        // null ConfigValue
        delegate.put("my.null", null);
        view = new ConfigValueMapView(delegate);
        entrySet = view.entrySet();
    }

    @AfterEach
    void teardownAfterEach() {
        delegate = null;
        view = null;
        entrySet = null;
    }

    private static Stream<Arguments> provideContainsScenarios() {
        return Stream.of(Arguments.of(new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234"), true), Arguments.of(new AbstractMap.SimpleImmutableEntry<>("my.prop", "9999"), false), Arguments.of(new AbstractMap.SimpleImmutableEntry<>("my.null.value", null), true), Arguments.of(new AbstractMap.SimpleImmutableEntry<>("non.existent", "value"), false));
    }

    @Test
    void entrySetIsLazyAndSingleton() {
        // The first call creates the set; subsequent calls must return the same instance.
        Set<Map.Entry<String, String>> first = view.entrySet();
        Set<Map.Entry<String, String>> second = view.entrySet();
        assertSame(first, second, "entrySet() should return the same Set instance on repeated calls");
    }

    @Test
    void entrySetSizeAndContent() {
        assertEquals(3, entrySet.size(), "Entry set should contain three entries");
        assertTrue(entrySet.contains(new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234")), "Entry for 'my.prop' with value '1234' must be present");
        assertTrue(entrySet.contains(new AbstractMap.SimpleImmutableEntry<>("my.null.value", null)), "Entry for 'my.null.value' with null value must be present");
        assertTrue(entrySet.contains(new AbstractMap.SimpleImmutableEntry<>("my.null", null)), "Entry for 'my.null' with null value must be present");
    }

    @Test
    void entrySetIteratorBehaviour() {
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // Collect entries via iterator to verify order‑independent content.
        Map<String, String> collected = new HashMap<>();
        while (it.hasNext()) {
            Map.Entry<String, String> e = it.next();
            collected.put(e.getKey(), e.getValue());
        }
        assertEquals(3, collected.size());
        assertEquals("1234", collected.get("my.prop"));
        assertNull(collected.get("my.null.value"));
        assertNull(collected.get("my.null"));
        // After exhaustion, hasNext must be false and next() must throw NoSuchElementException.
        assertFalse(it.hasNext());
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void entrySetIsUnmodifiable() {
        // The Set returned by entrySet() must reject mutation operations.
        Map.Entry<String, String> entry = new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(entry), "remove() must not be supported");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(entry), "add() must not be supported");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.clear(), "clear() must not be supported");
    }

    @Test
    void iteratorIsUnmodifiable() {
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        assertTrue(it.hasNext());
        // advance once
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must not be supported");
    }

    @Test
    void entrySetInitializationSizeMatchesDelegate() {
        // Use a fresh view with a delegate of size 2.
        Map<String, ConfigValue> twoEntries = new HashMap<>();
        twoEntries.put("host", ConfigValue.builder().withName("host").withValue("localhost").build());
        // null value
        twoEntries.put("port", ConfigValue.builder().withName("port").build());
        ConfigValueMapView twoView = new ConfigValueMapView(twoEntries);
        Set<Map.Entry<String, String>> set = twoView.entrySet();
        assertNotNull(set, "entrySet() must never return null");
        assertEquals(2, set.size(), "Set size must equal delegate map size");
    }

    @Test
    void entrySetCachingIdentity() {
        Set<Map.Entry<String, String>> first = view.entrySet();
        Set<Map.Entry<String, String>> second = view.entrySet();
        assertSame(first, second, "Subsequent calls must return the cached Set instance");
    }

    @Test
    void iteratorBehaviourNonNullConfigValue() {
        // Build a view with a single non‑null ConfigValue.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("host", ConfigValue.builder().withName("host").withValue("localhost").build());
        ConfigValueMapView v = new ConfigValueMapView(map);
        Iterator<Map.Entry<String, String>> it = v.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> entry = it.next();
        assertEquals("host", entry.getKey());
        assertEquals("localhost", entry.getValue());
    }

    @Test
    void iteratorBehaviourNullConfigValue() {
        // Map contains a key whose ConfigValue is null.
        Map<String, ConfigValue> map = new HashMap<>();
        map.put("port", null);
        ConfigValueMapView v = new ConfigValueMapView(map);
        Iterator<Map.Entry<String, String>> it = v.entrySet().iterator();
        assertTrue(it.hasNext());
        Map.Entry<String, String> entry = it.next();
        assertEquals("port", entry.getKey());
        assertNull(entry.getValue());
    }

    @Test
    void iteratorHasNextOnEmptyMap() {
        ConfigValueMapView emptyView = new ConfigValueMapView(Collections.emptyMap());
        Iterator<Map.Entry<String, String>> it = emptyView.entrySet().iterator();
        assertFalse(it.hasNext(), "Iterator should report no next element for empty delegate");
        assertThrows(NoSuchElementException.class, it::next);
    }

    @Test
    void sizeDelegationReflectsDelegateChanges() {
        // Initial size is 3 (setup in @BeforeEach)
        assertEquals(3, view.entrySet().size());
        // Add a new entry to the underlying delegate.
        delegate.put("new.key", ConfigValue.builder().withName("new.key").withValue("newVal").build());
        // The size view must reflect the updated delegate size.
        assertEquals(4, view.entrySet().size(), "entrySet().size() should delegate to the current delegate map size");
    }

    @Test
    void iteratorRemoveUnsupported() {
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        assertTrue(it.hasNext());
        it.next();
        assertThrows(UnsupportedOperationException.class, it::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    @Test
    void setAddUnsupported() {
        assertThrows(UnsupportedOperationException.class, () -> entrySet.add(new AbstractMap.SimpleImmutableEntry<>("newKey", "newVal")), "Set.add() must be unsupported");
    }

    @Test
    void setRemoveUnsupported() {
        Map.Entry<String, String> existing = new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234");
        assertThrows(UnsupportedOperationException.class, () -> entrySet.remove(existing), "Set.remove() must be unsupported");
    }

    @Test
    void setClearUnsupported() {
        assertThrows(UnsupportedOperationException.class, entrySet::clear, "Set.clear() must be unsupported");
    }

    @Test
    void entryImmutability() {
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        Map.Entry<String, String> entry = it.next();
        assertThrows(UnsupportedOperationException.class, () -> entry.setValue("newValue"), "SimpleImmutableEntry#setValue must throw UnsupportedOperationException");
    }

    @ParameterizedTest
    @MethodSource("provideContainsScenarios")
    void containsEntryMatchesKeyAndValue(Map.Entry<String, String> query, boolean expected) {
        assertEquals(expected, entrySet.contains(query), () -> "contains(" + query + ") expected to be " + expected);
    }

    @Test
    void setEqualsAnotherSetWithSameEntries() {
        Set<Map.Entry<String, String>> other = new HashSet<>(Arrays.asList(new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234"), new AbstractMap.SimpleImmutableEntry<>("my.null.value", null), new AbstractMap.SimpleImmutableEntry<>("my.null", null)));
        assertEquals(other, entrySet, "entrySet should be equal to another Set with identical entries");
    }

    @Test
    void setHashCodeConsistency() {
        Set<Map.Entry<String, String>> other = new HashSet<>(Arrays.asList(new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234"), new AbstractMap.SimpleImmutableEntry<>("my.null.value", null), new AbstractMap.SimpleImmutableEntry<>("my.null", null)));
        assertEquals(other.hashCode(), entrySet.hashCode(), "hashCode must be consistent with a standard HashSet containing the same entries");
    }

    @Test
    void iteratorReflectsConcurrentModification() {
        Iterator<Map.Entry<String, String>> it = entrySet.iterator();
        // Modify the underlying delegate after iterator creation.
        delegate.put("concurrent.key", ConfigValue.builder().withName("concurrent.key").withValue("val").build());
        // The next call should detect the structural change.
        assertThrows(ConcurrentModificationException.class, it::next, "Iterator must be fail‑fast and throw ConcurrentModificationException after concurrent modification");
    }

    @Test
    void entrySetIsEmptyReflectsDelegate() {
        ConfigValueMapView emptyView = new ConfigValueMapView(new HashMap<>());
        assertTrue(emptyView.entrySet().isEmpty(), "Empty delegate should result in empty entrySet");
        // Add an entry and verify the set is no longer empty.
        emptyView = new ConfigValueMapView(new HashMap<String, ConfigValue>() {

            {
                put("k", ConfigValue.builder().withName("k").withValue("v").build());
            }
        });
        assertFalse(emptyView.entrySet().isEmpty(), "Non‑empty delegate should make entrySet non‑empty");
    }

    @Test
    void toArrayReturnsCorrectEntries() {
        Object[] array = entrySet.toArray();
        // Convert to a list for easier assertions.
        ArrayList<Object> list = new ArrayList<>(Arrays.asList(array));
        // Expected entries.
        Set<Map.Entry<String, String>> expected = new HashSet<>(Arrays.asList(new AbstractMap.SimpleImmutableEntry<>("my.prop", "1234"), new AbstractMap.SimpleImmutableEntry<>("my.null.value", null), new AbstractMap.SimpleImmutableEntry<>("my.null", null)));
        assertEquals(expected.size(), list.size(), "toArray() size must match entrySet size");
        for (Object obj : list) {
            assertTrue(obj instanceof Map.Entry, "Array elements must be Map.Entry instances");
            @SuppressWarnings("unchecked")
            Map.Entry<String, String> e = (Map.Entry<String, String>) obj;
            assertTrue(expected.contains(e), "Array must contain entry: " + e);
        }
    }

    @Test
    void iteratorNextWithoutHasNextOnEmptyDelegate() {
        ConfigValueMapView emptyView = new ConfigValueMapView(Collections.emptyMap());
        Iterator<Map.Entry<String, String>> it = emptyView.entrySet().iterator();
        assertThrows(NoSuchElementException.class, it::next, "Calling next() on an empty iterator must throw NoSuchElementException");
    }

    @Test
    void entrySetSizeWithNullDelegateThrowsNPE() {
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        // Accessing size() forces the underlying Set to call delegate.size()
        assertThrows(NullPointerException.class, () -> nullDelegateView.entrySet().size(), "Calling size() when delegate is null must throw NullPointerException");
    }

    @Test
    void iteratorCreationWithNullDelegateThrowsNPE() {
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        assertThrows(NullPointerException.class, () -> nullDelegateView.entrySet().iterator(), "Creating an iterator when delegate is null must throw NullPointerException");
    }

    @Test
    void iteratorHasNextWithNullDelegateThrowsNPE() {
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        Iterator<Map.Entry<String, String>> it = nullDelegateView.entrySet().iterator();
        assertThrows(NullPointerException.class, it::hasNext, "hasNext() must throw NullPointerException when delegate is null");
    }
}
