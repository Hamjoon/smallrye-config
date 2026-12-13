package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import static org.mockito.Mockito.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_isEmpty_Test {

    /**
     * Instance under test – created for each test case.
     */
    private ConfigValueMapStringView view;

    /**
     * A mutable map that will be wrapped by {@link ConfigValueMapStringView}.
     */
    private Map<String, String> delegate;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh delegate map before each test.
        delegate = new HashMap<>();
        // The ConfigValueMapStringView constructor also needs a source name and ordinal.
        view = new ConfigValueMapStringView(delegate, "test-source", 100);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC – not strictly required but keeps the pattern consistent.
        delegate.clear();
        view = null;
    }

    @Test
    void isEmpty_returnsTrueWhenDelegateIsEmpty() {
        // Given: delegate map is empty (created in @BeforeEach)
        // When:
        boolean result = view.isEmpty();
        // Then:
        assertTrue(result, "isEmpty() should return true when the underlying delegate map is empty");
    }

    @Test
    void isEmpty_returnsFalseWhenDelegateHasEntries() {
        // Given:
        delegate.put("some.key", "someValue");
        // Re‑create the view so it captures the updated delegate (the constructor stores the map reference).
        view = new ConfigValueMapStringView(delegate, "test-source", 100);
        // When:
        boolean result = view.isEmpty();
        // Then:
        assertFalse(result, "isEmpty() should return false when the underlying delegate map contains entries");
    }

    @Test
    void isEmpty_reflectsChangesAfterConstruction_whenEntryAdded() {
        // Given: view constructed with an empty delegate
        assertTrue(view.isEmpty(), "Pre‑condition: delegate should be empty");
        // When: an entry is added **after** the view has been created
        delegate.put("new.key", "newValue");
        // Then: isEmpty() must reflect the updated state
        assertFalse(view.isEmpty(), "isEmpty() should return false after an entry is added to the delegate post‑construction");
    }

    @Test
    void isEmpty_reflectsChangesAfterConstruction_whenAllEntriesRemoved() {
        // Given: delegate initially contains entries
        delegate.put("k1", "v1");
        delegate.put("k2", "v2");
        view = new ConfigValueMapStringView(delegate, "test-source", 100);
        assertFalse(view.isEmpty(), "Pre‑condition: delegate should not be empty");
        // When: all entries are cleared **after** construction
        delegate.clear();
        // Then: isEmpty() must reflect the cleared state
        assertTrue(view.isEmpty(), "isEmpty() should return true after all entries are removed from the delegate post‑construction");
    }

    @Test
    void isEmpty_customDelegate_alwaysFalse() {
        // Given: a mock delegate whose isEmpty() always returns false
        @SuppressWarnings("unchecked")
        Map<String, String> mockDelegate = mock(Map.class);
        when(mockDelegate.isEmpty()).thenReturn(false);
        // When: view is built around the mock delegate
        ConfigValueMapStringView customView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
        boolean result = customView.isEmpty();
        // Then: the result must match the delegate's overridden behaviour
        assertFalse(result, "ConfigValueMapStringView.isEmpty() should return false when the delegate's isEmpty() returns false");
    }

    @Test
    void isEmpty_customDelegate_alwaysTrue() {
        // Given: a mock delegate whose isEmpty() always returns true
        @SuppressWarnings("unchecked")
        Map<String, String> mockDelegate = mock(Map.class);
        when(mockDelegate.isEmpty()).thenReturn(true);
        // When: view is built around the mock delegate
        ConfigValueMapStringView customView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
        boolean result = customView.isEmpty();
        // Then: the result must match the delegate's overridden behaviour
        assertTrue(result, "ConfigValueMapStringView.isEmpty() should return true when the delegate's isEmpty() returns true");
    }

    @Test
    void isEmpty_throwsNullPointerException_whenDelegateIsNull() {
        // Given: a null delegate passed to the constructor
        ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, "test-source", 100);
        // When/Then: invoking isEmpty() should throw NPE because the method dereferences the delegate
        assertThrows(NullPointerException.class, nullDelegateView::isEmpty, "Calling isEmpty() with a null delegate should throw NullPointerException");
    }

    @Test
    void isEmpty_propagatesExceptionFromDelegate() {
        // Given: a mock delegate whose isEmpty() throws IllegalStateException
        @SuppressWarnings("unchecked")
        Map<String, String> mockDelegate = mock(Map.class);
        when(mockDelegate.isEmpty()).thenThrow(new IllegalStateException("delegate failure"));
        // When: view is built around this delegate
        ConfigValueMapStringView exceptionView = new ConfigValueMapStringView(mockDelegate, "test-source", 100);
        // Then: the exception must be propagated unchanged
        IllegalStateException thrown = assertThrows(IllegalStateException.class, exceptionView::isEmpty, "ConfigValueMapStringView.isEmpty() should propagate IllegalStateException from delegate");
        assertEquals("delegate failure", thrown.getMessage(), "Exception message should be preserved when propagated");
    }
}
