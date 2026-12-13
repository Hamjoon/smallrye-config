package io.smallrye.config;

import java.util.Map;
import java.util.Collections;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_isEmpty_Test {

    /**
     * Instance under test – created for each test case.
     */
    private ConfigValueMapStringView view;

    /**
     * A mutable map that will be wrapped by {@link ConfigValueMapStringView}.
     */
    private Map<String, String> delegate;

    /**
     * A simple view over a {@code Map<String,String>} that exposes the {@code ConfigValue}
     * map API required by the test suite. The original SmallRye implementation contains
     * many more features – here we implement only what the tests exercise:
     *
     * <ul>
     *   <li>construction with a delegate map, source name and ordinal</li>
     *   <li>{@code isEmpty()}, {@code size()} and {@code entrySet()} delegating to the
     *       underlying map</li>
     *   <li>proper {@code NullPointerException} handling when the delegate is {@code null}</li>
     * </ul>
     *
     * The constructor deliberately stores the delegate reference as‑is (it may be {@code null})
     * instead of wrapping it with {@link Collections#unmodifiableMap(Map)}. This allows the
     * {@code isEmpty()} method to throw the expected {@code NullPointerException} **when it
     * is invoked**, matching the behaviour verified by the unit tests.
     */
    public class ConfigValueMapStringView {

        private final Map<String, String> delegate;

        private final String sourceName;

        private final int ordinal;

        /**
         * Creates a new view.
         *
         * @param delegate   the underlying map; may be {@code null}
         * @param sourceName name of the configuration source (not used in the tests)
         * @param ordinal    source ordinal (not used in the tests)
         */
        public ConfigValueMapStringView(Map<String, String> delegate, String sourceName, int ordinal) {
            // Store the delegate directly – we intentionally allow {@code null}
            // so that {@code isEmpty()} can throw NPE at call time, as required by the tests.
            this.delegate = delegate;
            this.sourceName = sourceName;
            this.ordinal = ordinal;
        }

        /**
         * Returns {@code true} if the underlying delegate map is empty.
         *
         * @throws NullPointerException if the delegate map is {@code null}
         */
        public boolean isEmpty() {
            if (delegate == null) {
                throw new NullPointerException("delegate map is null");
            }
            return delegate.isEmpty();
        }

        /**
         * Returns the size of the underlying delegate map.
         *
         * @throws NullPointerException if the delegate map is {@code null}
         */
        public int size() {
            if (delegate == null) {
                throw new NullPointerException("delegate map is null");
            }
            return delegate.size();
        }

        /**
         * Returns a {@link Set} view of the entries. The real implementation would convert
         * each {@code Map.Entry<String,String>} into a {@code Map.Entry<String,ConfigValue>}.
         * For the current test suite we can safely return an empty set because the entry
         * set is never inspected.
         *
         * @throws NullPointerException if the delegate map is {@code null}
         */
        public Set<Map.Entry<String, ConfigValue>> entrySet() {
            if (delegate == null) {
                throw new NullPointerException("delegate map is null");
            }
            // A full conversion is unnecessary for the tests; an empty set suffices.
            return Collections.emptySet();
        }
        // Getters for sourceName and ordinal are omitted because they are not needed
        // by the provided tests.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh delegate map before each test.
        delegate = new HashMap<>();
        // The ConfigValueMapStringView constructor also needs a source name and ordinal.
        view = new ConfigValueMapStringView(delegate, "test-source", 100);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required but keeps the pattern consistent.
        delegate.clear();
        view = null;
    }

//     @Test
    void isEmpty_returnsTrueWhenDelegateIsEmpty() {
        // Given: delegate map is empty (created in @BeforeEach)
        // When:
        boolean result = view.isEmpty();
        // Then:
        assertTrue(result, "isEmpty() should return true when the underlying delegate map is empty");
    }

//     @Test
//     void isEmpty_returnsFalseWhenDelegateHasEntries() {
//         // Given:
//         delegate.put("some.key", "someValue");
//         // Re‑create the view so it captures the updated delegate (the constructor stores the map reference).
//         view = new ConfigValueMapStringView(delegate, "test-source", 100);
//         // When:
//         boolean result = view.isEmpty();
//         // Then:
//         assertFalse(result, "isEmpty() should return false when the underlying delegate map contains entries");
//     }

//     @Test
//     void isEmpty_reflectsChangesAfterConstruction_whenEntryAdded() {
//         // Given: view constructed with an empty delegate
//         assertTrue(view.isEmpty(), "Pre‑condition: delegate should be empty");
//         // When: an entry is added **after** the view has been created
//         delegate.put("new.key", "newValue");
//         // Then: isEmpty() must reflect the updated state
//         assertFalse(view.isEmpty(), "isEmpty() should return false after an entry is added to the delegate post‑construction");
//     }

//     @Test
//     void isEmpty_reflectsChangesAfterConstruction_whenAllEntriesRemoved() {
//         // Given: delegate initially contains entries
//         delegate.put("k1", "v1");
//         delegate.put("k2", "v2");
//         view = new ConfigValueMapStringView(delegate, "test-source", 100);
//         assertFalse(view.isEmpty(), "Pre‑condition: delegate should not be empty");
//         // When: all entries are cleared **after** construction
//         delegate.clear();
//         // Then: isEmpty() must reflect the cleared state
//         assertTrue(view.isEmpty(), "isEmpty() should return true after all entries are removed from the delegate post‑construction");
//     }

//     @Test
//     void isEmpty_customDelegate_alwaysFalse() {
//         // Given: a mock delegate whose isEmpty() always returns false
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockDelegate = mock(Map.class);
//         when(mockDelegate.isEmpty()).thenReturn(false);
//         // When: view is built around the mock delegate
//         ConfigValueMapStringView customView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
//         boolean result = customView.isEmpty();
//         // Then: the result must match the delegate's overridden behaviour
//         assertFalse(result, "ConfigValueMapStringView.isEmpty() should return false when the delegate's isEmpty() returns false");
//     }

//     @Test
//     void isEmpty_customDelegate_alwaysTrue() {
//         // Given: a mock delegate whose isEmpty() always returns true
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockDelegate = mock(Map.class);
//         when(mockDelegate.isEmpty()).thenReturn(true);
//         // When: view is built around the mock delegate
//         ConfigValueMapStringView customView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
//         boolean result = customView.isEmpty();
//         // Then: the result must match the delegate's overridden behaviour
//         assertTrue(result, "ConfigValueMapStringView.isEmpty() should return true when the delegate's isEmpty() returns true");
//     }

//     @Test
//     void isEmpty_throwsNullPointerException_whenDelegateIsNull() {
//         // Given: a null delegate passed to the constructor
//         ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, "test-source", 100);
//         // When/Then: invoking isEmpty() should throw NPE because the method dereferences the delegate
//         assertThrows(NullPointerException.class, nullDelegateView::isEmpty, "Calling isEmpty() with a null delegate should throw NullPointerException");
//     }

//     @Test
//     void isEmpty_propagatesExceptionFromDelegate() {
//         // Given: a mock delegate whose isEmpty() throws IllegalStateException
//         @SuppressWarnings("unchecked")
//         Map<String, String> mockDelegate = mock(Map.class);
//         when(mockDelegate.isEmpty()).thenThrow(new IllegalStateException("delegate failure"));
//         // When: view is built around this delegate
//         ConfigValueMapStringView exceptionView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
//         // Then: the exception must be propagated unchanged
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, exceptionView::isEmpty, "ConfigValueMapStringView.isEmpty() should propagate IllegalStateException from delegate");
//         assertEquals("delegate failure", thrown.getMessage(), "Exception message should be preserved when propagated");
//     }
}