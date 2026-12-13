package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_values_Test {

    private ConfigValueMapView view;

    private Map<String, ConfigValue> delegate;

    @BeforeEach
    void setupBeforeEach() {
        // LinkedHashMap preserves insertion order – useful for iterator order tests.
        delegate = new LinkedHashMap<>();
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        delegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").// ConfigValue with a null value
        build());
        // explicit null ConfigValue
        delegate.put("my.null", null);
        view = new ConfigValueMapView(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required.
        view = null;
        delegate = null;
    }

    @Test
    void valuesSizeAndContent() {
        Collection<String> values = view.values();
        assertEquals(3, values.size(), "The values collection should contain three elements");
        assertTrue(values.contains("1234"), "The collection must contain the non‑null value");
        assertTrue(values.contains(null), "The collection must contain null values (both a null ConfigValue and a ConfigValue with null value)");
    }

    @Test
    void valuesIsUnmodifiable() {
        Collection<String> values = view.values();
        assertThrows(UnsupportedOperationException.class, () -> values.remove("1234"), "Removing an element from the values collection must throw UnsupportedOperationException");
    }

    @Test
    void valuesIsCached() {
        Collection<String> firstCall = view.values();
        Collection<String> secondCall = view.values();
        assertSame(firstCall, secondCall, "Subsequent calls to values() must return the same cached collection instance");
    }

    @Test
    void iteratorTransformsConfigValueToString() {
        Iterator<String> iterator = view.values().iterator();
        // Expected order follows the insertion order of the LinkedHashMap.
        assertTrue(iterator.hasNext());
        assertEquals("1234", iterator.next());
        assertTrue(iterator.hasNext());
        // ConfigValue with null value
        assertNull(iterator.next());
        assertTrue(iterator.hasNext());
        // explicit null ConfigValue
        assertNull(iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorDoesNotSupportRemove() {
        Iterator<String> iterator = view.values().iterator();
        assertTrue(iterator.hasNext());
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    /**
     * values() on a freshly created view with a simple delegate (two entries).
     */
    @Test
    void firstCallInitialisation_twoEntries() {
        Map<String, ConfigValue> simpleDelegate = new LinkedHashMap<>();
        simpleDelegate.put("a", ConfigValue.builder().withName("a").withValue("valA").build());
        simpleDelegate.put("b", ConfigValue.builder().withName("b").withValue("valB").build());
        ConfigValueMapView simpleView = new ConfigValueMapView(simpleDelegate);
        Collection<String> values = simpleView.values();
        assertNotNull(values, "values() must never return null");
        assertEquals(2, values.size(), "Collection size must match delegate size");
        assertTrue(values.contains("valA"));
        assertTrue(values.contains("valB"));
    }

    /**
     * Verify that the cached collection instance is reused on a second call.
     */
    @Test
    void firstCallInitialisation_cachedInstance() {
        Collection<String> first = view.values();
        Collection<String> second = view.values();
        assertSame(first, second, "The cached collection must be returned on subsequent calls");
    }

    /**
     * values() on an empty delegate map.
     */
    @Test
    void emptyDelegate_returnsEmptyCollection() {
        ConfigValueMapView emptyView = new ConfigValueMapView(new LinkedHashMap<>());
        Collection<String> values = emptyView.values();
        assertNotNull(values, "values() must not be null even for an empty delegate");
        assertEquals(0, values.size(), "Size must be zero for an empty delegate");
        assertFalse(values.iterator().hasNext(), "Iterator should have no elements");
    }

    /**
     * Single entry where the ConfigValue itself is null.
     */
    @Test
    void nullConfigValue_singleEntry() {
        Map<String, ConfigValue> map = new LinkedHashMap<>();
        map.put("x", null);
        ConfigValueMapView nullValueView = new ConfigValueMapView(map);
        Collection<String> values = nullValueView.values();
        assertEquals(1, values.size(), "Collection size must reflect the single null ConfigValue entry");
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "Iterator should yield null for a null ConfigValue");
        assertFalse(it.hasNext());
    }

    /**
     * Single entry where ConfigValue.getValue() returns null.
     */
    @Test
    void configValueWithNullValue_singleEntry() {
        ConfigValue cv = ConfigValue.builder().withName("y").// no value set => getValue() returns null
        build();
        Map<String, ConfigValue> map = new LinkedHashMap<>();
        map.put("y", cv);
        ConfigValueMapView view = new ConfigValueMapView(map);
        Collection<String> values = view.values();
        assertEquals(1, values.size(), "Collection size must be 1");
        Iterator<String> it = values.iterator();
        assertTrue(it.hasNext());
        assertNull(it.next(), "Iterator should yield null when ConfigValue.getValue() is null");
        assertFalse(it.hasNext());
    }

    /**
     * Mutation of the delegate after the collection has been cached.
     */
    @Test
    void delegateMutation_reflectedInCollection() {
        // Initial delegate with a single entry.
        Map<String, ConfigValue> mutableDelegate = new LinkedHashMap<>();
        mutableDelegate.put("a", ConfigValue.builder().withName("a").withValue("valA").build());
        ConfigValueMapView mutableView = new ConfigValueMapView(mutableDelegate);
        // caches the collection
        Collection<String> cached = mutableView.values();
        // Mutate the underlying delegate.
        mutableDelegate.put("b", ConfigValue.builder().withName("b").withValue("valB").build());
        // The cached collection must reflect the new size.
        assertEquals(2, cached.size(), "Cached collection size must reflect additions to the delegate map");
        // A fresh iterator should see both values (order not important).
        // same instance
        Collection<String> fresh = mutableView.values();
        assertTrue(fresh.contains("valA"));
        assertTrue(fresh.contains("valB"));
    }

    /**
     * Verify that the same Collection instance is returned after delegate mutation.
     */
    @Test
    void delegateMutation_cachedInstanceUnchanged() {
        Map<String, ConfigValue> mutableDelegate = new LinkedHashMap<>();
        mutableDelegate.put("a", ConfigValue.builder().withName("a").withValue("valA").build());
        ConfigValueMapView mutableView = new ConfigValueMapView(mutableDelegate);
        Collection<String> first = mutableView.values();
        mutableDelegate.put("b", ConfigValue.builder().withName("b").withValue("valB").build());
        Collection<String> second = mutableView.values();
        assertSame(first, second, "The collection instance must remain the same after delegate mutation");
    }

    /**
     * Collection.add must throw UnsupportedOperationException.
     */
    @Test
    void collectionAddUnsupported() {
        Collection<String> values = view.values();
        assertThrows(UnsupportedOperationException.class, () -> values.add("newValue"), "Attempting to add to the values collection must throw UnsupportedOperationException");
    }

    /**
     * Iterator.remove must throw UnsupportedOperationException (already covered, but kept for completeness).
     */
    @Test
    void iteratorRemoveUnsupported() {
        Iterator<String> iterator = view.values().iterator();
        assertTrue(iterator.hasNext());
        // advance to a valid element
        iterator.next();
        assertThrows(UnsupportedOperationException.class, iterator::remove, "Iterator.remove() must throw UnsupportedOperationException");
    }

    /**
     * Creating a view with a null delegate should result in NPE when values() is invoked.
     */
    @Test
    void nullDelegate_throwsNPE() {
        ConfigValueMapView nullDelegateView = new ConfigValueMapView(null);
        assertThrows(NullPointerException.class, nullDelegateView::values, "Calling values() on a view with a null delegate must throw NullPointerException");
    }
}
