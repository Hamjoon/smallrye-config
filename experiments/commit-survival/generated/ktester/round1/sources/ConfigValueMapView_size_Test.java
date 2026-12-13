package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapView_size_Test {

    private Map<String, ConfigValue> delegate;

    private ConfigValueMapView view;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * GIVEN: a mutable map containing three entries – two with a concrete value and
         * one with a null ConfigValue (the view must treat the null as a null value).
         */
        delegate = new HashMap<>();
        delegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        // value is null
        delegate.// value is null
        put(// value is null
        "my.null.value", ConfigValue.builder().withName("my.null.value").build());
        // explicit null entry
        delegate.put("my.null", null);
        // The view creates an unmodifiable copy of the supplied map
        view = new ConfigValueMapView(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up references to help GC; not strictly required but mirrors the template
        delegate = null;
        view = null;
    }

    private static Stream<Arguments> sizeProvider() {
        ConfigValue cv1 = ConfigValue.builder().withName("a").withValue("1").build();
        ConfigValue cv2 = ConfigValue.builder().withName("b").withValue("2").build();
        ConfigValue cv3 = ConfigValue.builder().withName("c").withValue("3").build();
        Map<String, ConfigValue> empty = Collections.emptyMap();
        Map<String, ConfigValue> single = new HashMap<>();
        single.put("one", cv1);
        Map<String, ConfigValue> five = new HashMap<>();
        five.put("k1", cv1);
        five.put("k2", cv2);
        five.put("k3", cv3);
        // null value
        five.put("k4", ConfigValue.builder().withName("k4").build());
        // explicit null entry
        five.put("k5", null);
        Map<String, ConfigValue> nullValues = new HashMap<>();
        nullValues.put("n1", null);
        nullValues.put("n2", null);
        return Stream.of(Arguments.of(empty, 0, "When the underlying delegate map is empty, size() should return 0."), Arguments.of(single, 1, "When the delegate map contains a single entry, size() should return 1."), Arguments.of(five, 5, "When the delegate map contains five entries, size() should return 5."), Arguments.of(nullValues, 2, "Entries with null ConfigValue values are still counted; size() = 2."));
    }

//     @Test
//     void size_returnsDelegateSize() {
//         // GIVEN a view built on the supplied map
//         view = new ConfigValueMapView(map);
//         // THEN size() must reflect the number of entries in that map
//         assertEquals(expectedSize, view.size(), description);
//     }

    @Test
    void size_isUnchangedWhenOriginalMapIsModifiedAfterConstruction() {
        // WHEN: we modify the original mutable map after the view has been created
        delegate.put("new.key", ConfigValue.builder().withName("new.key").withValue("new").build());
        // THEN: the view's size must remain unchanged because it works on an unmodifiable copy
        assertEquals(3, view.size(), "size() should remain unchanged after the original map is mutated");
    }

    /* -------------------------------------------------------------
     *  Tests that verify view reflects changes to the original map
     * ------------------------------------------------------------- */
    @Test
    void size_reflectsDelegateModificationsAfterConstruction() {
        // GIVEN a delegate with a single entry
        delegate.put("first", ConfigValue.builder().withName("first").withValue("v1").build());
        view = new ConfigValueMapView(delegate);
        // WHEN two more entries are added to the original map
        delegate.put("second", ConfigValue.builder().withName("second").withValue("v2").build());
        delegate.put("third", ConfigValue.builder().withName("third").withValue("v3").build());
        // THEN the view size must reflect the updated count (3)
        assertEquals(3, view.size(), "The view should reflect changes in the delegate after construction; size() = 3");
    }

    /* -------------------------------------------------------------
     *  Tests for mutation operations performed via the view itself
     * ------------------------------------------------------------- */
    @Test
    void size_afterRemoveViaView() {
        // GIVEN a view with a single entry
        delegate.put("only", ConfigValue.builder().withName("only").withValue("v").build());
        view = new ConfigValueMapView(delegate);
        // WHEN the entry is removed through the view
        view.remove("only");
        // THEN size() becomes 0
        assertEquals(0, view.size(), "After removing the only entry via the view, size() should be 0");
    }

    @Test
    void size_afterClearViaView() {
        // GIVEN a view with three entries
        delegate.put("a", ConfigValue.builder().withName("a").withValue("1").build());
        delegate.put("b", ConfigValue.builder().withName("b").withValue("2").build());
        delegate.put("c", ConfigValue.builder().withName("c").withValue("3").build());
        view = new ConfigValueMapView(delegate);
        // WHEN clear() is invoked on the view
        view.clear();
        // THEN size() is 0
        assertEquals(0, view.size(), "After clear() on the view, size() should be 0");
    }

    @Test
    void size_afterPutReplacingExistingKey() {
        // GIVEN a view with two distinct keys
        delegate.put("x", ConfigValue.builder().withName("x").withValue("old").build());
        delegate.put("y", ConfigValue.builder().withName("y").withValue("val").build());
        view = new ConfigValueMapView(delegate);
        // WHEN put() is used to replace the value of an existing key
        view.put("x", "new");
        // THEN size remains unchanged (2)
        assertEquals(2, view.size(), "Replacing the value for an existing key must not change the size");
    }

    @Test
    void size_afterPutAllAddsDistinctKeys() {
        // GIVEN a view backed by a delegate containing two entries
        delegate.put("k1", ConfigValue.builder().withName("k1").withValue("v1").build());
        delegate.put("k2", ConfigValue.builder().withName("k2").withValue("v2").build());
        view = new ConfigValueMapView(delegate);
        // AND a map with two new distinct keys
        Map<String, String> extra = new HashMap<>();
        extra.put("k3", "v3");
        extra.put("k4", "v4");
        // WHEN putAll() is called on the view
        view.putAll(extra);
        // THEN size becomes 4
        assertEquals(4, view.size(), "putAll() with two new keys should increase size to 4");
    }

    @Test
    void size_withUnmodifiableDelegate() {
        // GIVEN an unmodifiable delegate containing three entries
        Map<String, ConfigValue> base = new HashMap<>();
        base.put("a", ConfigValue.builder().withName("a").withValue("1").build());
        base.put("b", ConfigValue.builder().withName("b").withValue("2").build());
        base.put("c", ConfigValue.builder().withName("c").withValue("3").build());
        Map<String, ConfigValue> unmodifiable = Collections.unmodifiableMap(base);
        view = new ConfigValueMapView(unmodifiable);
        // THEN size() correctly reports 3
        assertEquals(3, view.size(), "Size must be reported correctly even when the underlying delegate is unmodifiable");
    }

    /* -------------------------------------------------------------
     *  Exception propagation tests
     * ------------------------------------------------------------- */
    @Test
    void size_throws_NullPointerException_whenDelegateIsNull() {
        // GIVEN a view constructed with a null delegate
        ConfigValueMapView nullView = new ConfigValueMapView(null);
        // THEN calling size() should throw NPE
        assertThrows(NullPointerException.class, nullView::size, "size() must throw NullPointerException when the delegate is null");
    }

    @Test
    void size_propagates_UnsupportedOperationException_fromDelegate(@Mock Map<String, ConfigValue> mockDelegate) {
        // GIVEN a mock delegate whose size() throws UnsupportedOperationException
        when(mockDelegate.size()).thenThrow(new UnsupportedOperationException("not supported"));
        ConfigValueMapView mockView = new ConfigValueMapView(mockDelegate);
        // THEN size() must propagate that exception
        assertThrows(UnsupportedOperationException.class, mockView::size, "size() should propagate UnsupportedOperationException from the delegate");
    }

    @Test
    void size_propagates_IllegalStateException_fromDelegate(@Mock Map<String, ConfigValue> mockDelegate) {
        // GIVEN a mock delegate whose size() throws IllegalStateException
        when(mockDelegate.size()).thenThrow(new IllegalStateException("corrupted"));
        ConfigValueMapView mockView = new ConfigValueMapView(mockDelegate);
        // THEN size() must propagate that exception
        assertThrows(IllegalStateException.class, mockView::size, "size() should propagate IllegalStateException from the delegate");
    }
}