package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ConfigValueMapStringView_size_Test {

    private ConfigValueMapStringView view;

    private Map<String, String> delegate;

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a delegate map with two entries (one value is null)
        delegate = new HashMap<>();
        delegate.put("my.prop", "1234");
        delegate.put("my.null", null);
        // Create the view that is under test
        view = new ConfigValueMapStringView(delegate, "test", 1);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse between tests
        view = null;
        delegate = null;
    }

    /**
     * Supplies the different delegate maps used by {@link #sizeVarious(Map, int)}.
     *
     * <p>Cases correspond to the JSON test cases:
     * <ul>
     *   <li>empty map → 0</li>
     *   <li>three entries → 3</li>
     *   <li>two entries → 2</li>
     * </ul>
     *
     * @return a stream of arguments
     */
    private static Stream<Arguments> sizeProvider() {
        return Stream.of(// Case: empty delegate map
        Arguments.of(Collections.emptyMap(), 0), // Case: delegate map contains three key‑value pairs
        Arguments.of(Map.of("first", "1", "second", "2", "third", "3"), 3), // Case: delegate map contains two key‑value pairs
        Arguments.of(Map.of("alpha", "A", "beta", "B"), 2));
    }

    @Test
    void size() {
        // The view should report the same size as the underlying delegate map
        assertEquals(2, view.size(), "size() should return the number of entries in the delegate map");
    }

    @Test
    void sizeWhenEmpty() {
        // Replace the delegate with an empty map and recreate the view
        delegate.clear();
        view = new ConfigValueMapStringView(delegate, "test", 1);
        assertEquals(0, view.size(), "size() should be 0 for an empty delegate map");
    }

    /**
     * Parameterised test that verifies {@code size()} returns the exact number of
     * entries present in the underlying delegate map.
     *
     * @param delegateMap the map supplied to the view
     * @param expectedSize the size we expect {@code view.size()} to return
     */
    @ParameterizedTest(name = "{index}: delegate size = {1} → expected view size = {2}")
    @MethodSource("sizeProvider")
    void sizeVarious(Map<String, String> delegateMap, int expectedSize) {
        // Create a fresh view for each argument set
        ConfigValueMapStringView localView = new ConfigValueMapStringView(delegateMap, "test", 1);
        assertEquals(expectedSize, localView.size(), () -> "size() should match the delegate map size of " + expectedSize);
    }

    /**
     * Verifies that a {@code null} delegate results in a {@link NullPointerException}
     * when {@code size()} is invoked. This matches the defensive‑programming expectation
     * described in the test specification.
     */
    @Test
    void sizeWhenDelegateIsNull() {
        ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, "test", 1);
        assertThrows(NullPointerException.class, nullDelegateView::size, "size() should throw NullPointerException when the delegate map is null");
    }
}
