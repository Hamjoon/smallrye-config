package io.smallrye.config;

import java.util.stream.Collectors;

// @ExtendWith(MockitoExtension.class)
// class ConfigValueMapView_isEmpty_Test extends AbstractMap<String, String> {

//     private Map<String, ConfigValue> emptyDelegate;

    private ConfigValueMapView emptyView;

//     private Map<String, ConfigValue> nonEmptyDelegate;

    private ConfigValueMapView nonEmptyView;

    /**
     * The underlying delegate map.  It may be {@code null} – in that case any
     * attempt to query the view (e.g. {@code isEmpty()}) must throw a
     * {@link NullPointerException}.
     */
//     private final Map<String, ConfigValue> delegate;

    /**
     * A map whose {@code isEmpty()} always throws {@link IllegalStateException}.
     */
//     private static final class ThrowingMap extends AbstractMap<String, ConfigValue> {

//         @Override
//         public Set<Entry<String, ConfigValue>> entrySet() {
//             return Collections.emptySet();
//         }

        @Override
        public boolean isEmpty() {
            throw new IllegalStateException("forced for test");
        }
    }

    /**
     * A map that pretends to be empty via {@code isEmpty()} but actually contains
     * a single entry. Used to verify that {@code ConfigValueMapView} trusts the
     * delegate's {@code isEmpty()} result.
     */
//     private static final class FakeEmptyMap extends AbstractMap<String, ConfigValue> {

//         private final Set<Entry<String, ConfigValue>> entries = Set.of(new AbstractMap.SimpleEntry<>("fakeKey", ConfigValue.builder().withName("fakeKey").withValue("fakeValue").build()));

//         @Override
//         public Set<Entry<String, ConfigValue>> entrySet() {
//             return entries;
//         }

        @Override
        public boolean isEmpty() {
            // deliberately lie about emptiness
            return true;
        }
    }

    /**
     * A map whose {@code isEmpty()} throws {@link UnsupportedOperationException}.
     */
//     private static final class UnsupportedOpMap extends AbstractMap<String, ConfigValue> {

//         @Override
//         public Set<Entry<String, ConfigValue>> entrySet() {
//             return Collections.emptySet();
//         }

        @Override
        public boolean isEmpty() {
            throw new UnsupportedOperationException("unsupported for test");
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Prepare an empty delegate and its view.
        emptyDelegate = new HashMap<>();
        emptyView = new ConfigValueMapView(emptyDelegate);
        // Prepare a non‑empty delegate and its view.
        nonEmptyDelegate = new HashMap<>();
        nonEmptyDelegate.put("my.prop", ConfigValue.builder().withName("my.prop").withValue("1234").build());
        nonEmptyDelegate.put("my.null.value", ConfigValue.builder().withName("my.null.value").build());
        // a null ConfigValue entry is also allowed – it will be represented as a null value in the view
        nonEmptyDelegate.put("my.null", null);
        nonEmptyView = new ConfigValueMapView(nonEmptyDelegate);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid accidental reuse.
        emptyDelegate = null;
        emptyView = null;
        nonEmptyDelegate = null;
        nonEmptyView = null;
    }

//     @Test
//     void whenDelegateIsEmpty_isEmptyReturnsTrue() {
//         assertTrue(emptyView.isEmpty(), "ConfigValueMapView should report empty when the underlying delegate map is empty");
//     }

//     @Test
//     void whenDelegateIsNotEmpty_isEmptyReturnsFalse() {
//         assertFalse(nonEmptyView.isEmpty(), "ConfigValueMapView should report non‑empty when the underlying delegate map contains entries");
//     }

//     @Test
//     void whenDelegateIsNull_isEmptyThrowsNullPointerException() {
//         ConfigValueMapView view = new ConfigValueMapView(null);
//         assertThrows(NullPointerException.class, view::isEmpty, "Calling isEmpty() on a view constructed with a null delegate must throw NPE");
//     }

//     @Test
//     void afterAddingEntryToMutableDelegate_isEmptyReflectsNewState() {
//         // Start with an empty mutable map.
//         Map<String, ConfigValue> mutable = new HashMap<>();
//         ConfigValueMapView view = new ConfigValueMapView(mutable);
//         // Initially empty.
//         assertTrue(view.isEmpty(), "View should be empty before any entry is added");
//         // Add an entry *after* the view has been created.
//         mutable.put("new.key", ConfigValue.builder().withName("new.key").withValue("newValue").build());
//         // The view must see the updated state.
//         assertFalse(view.isEmpty(), "View should report non‑empty after a new entry is added to the underlying map");
//     }

//     @Test
//     void afterClearingDelegate_isEmptyReturnsTrue() {
//         // Create a view over a non‑empty mutable map.
//         Map<String, ConfigValue> mutable = new HashMap<>(Map.of("k1", ConfigValue.builder().withName("k1").withValue("v1").withConfigSourceOrdinal(1).build()));
//         ConfigValueMapView view = new ConfigValueMapView(mutable);
//         // Verify the view sees the map as non‑empty.
//         assertFalse(view.isEmpty(), "Pre‑condition: view should be non‑empty before clearing");
//         // Clear the underlying map.
//         mutable.clear();
//         // The view must now report empty.
//         assertTrue(view.isEmpty(), "View should report empty after the underlying delegate map has been cleared");
//     }

//     @Test
//     void whenDelegateThrowsIllegalStateException_isEmptyPropagatesIt() {
//         ConfigValueMapView view = new ConfigValueMapView(new ThrowingMap());
//         assertThrows(IllegalStateException.class, view::isEmpty, "The IllegalStateException thrown by delegate.isEmpty() must propagate unchanged");
//     }

//     @Test
//     void withLargeDelegate_isEmptyReturnsFalse() {
//         // Build a map with 1,000 entries.
//         Map<String, ConfigValue> large = IntStream.range(0, 1000).boxed().collect(Collectors.toMap(i -> "k" + i, i -> ConfigValue.builder().withName("k" + i).withValue("v" + i).withConfigSourceOrdinal(i).build()));
//         ConfigValueMapView view = new ConfigValueMapView(large);
//         assertFalse(view.isEmpty(), "A view over a large (1,000‑entry) delegate must report non‑empty");
//     }

//     @Test
//     void viewUsesDelegateIsEmpty_notSizeOrEntrySet() {
//         ConfigValueMapView view = new ConfigValueMapView(new FakeEmptyMap());
//         // FakeEmptyMap reports isEmpty() == true even though entrySet has one element.
//         assertTrue(view.isEmpty(), "ConfigValueMapView must rely on delegate.isEmpty() – it should return true in this scenario");
//     }

//     @Test
//     void whenDelegateThrowsUnsupportedOperationException_isEmptyPropagatesIt() {
//         ConfigValueMapView view = new ConfigValueMapView(new UnsupportedOpMap());
//         assertThrows(UnsupportedOperationException.class, view::isEmpty, "UnsupportedOperationException from delegate.isEmpty() must propagate");
//     }

    /**
     * Returns {@code true} if the underlying delegate map is empty.
     *
     * @throws NullPointerException if the delegate map is {@code null}
     */
    @Override
    public boolean isEmpty() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        return delegate.isEmpty();
    }

    /**
     * Returns the number of entries in the underlying delegate map.
     *
     * @throws NullPointerException if the delegate map is {@code null}
     */
    @Override
    public int size() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        return delegate.size();
    }

    /**
     * Returns a {@link Set} view of the entries in this map.  Each entry's
     * value is the {@code String} representation of the corresponding
     * {@link ConfigValue}.  If a {@code ConfigValue} is {@code null} the map
     * entry's value is also {@code null}.
     *
     * @throws NullPointerException if the delegate map is {@code null}
     */
//     @Override
//     public Set<Entry<String, String>> entrySet() {
//         if (delegate == null) {
//             throw new NullPointerException("delegate map is null");
//         }
//         return delegate.entrySet().stream().map(e -> new AbstractMap.SimpleImmutableEntry<>(e.getKey(), (e.getValue() == null) ? null : e.getValue().getValue())).collect(Collectors.toSet());
//     }
}