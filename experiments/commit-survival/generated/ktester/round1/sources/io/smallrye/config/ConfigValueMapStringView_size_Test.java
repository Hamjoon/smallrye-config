package io.smallrye.config;

import java.util.Map;
import java.util.Collections;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;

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
        return Stream.of(Arguments.of(Collections.emptyMap(), 0), Arguments.of(Map.of("first", "1", "second", "2", "third", "3"), 3), Arguments.of(Map.of("alpha", "A", "beta", "B"), 2));
    }

    @Test
    void size() {
        // The delegate contains two entries, so view.size() should return 2
        Assertions.assertEquals(2, view.size(), "size() should return the number of entries in the delegate map");
    }

    @Test
    void sizeWhenEmpty() {
        // Replace the delegate with an empty map and recreate the view
        delegate.clear();
        view = new ConfigValueMapStringView(delegate, "test", 1);
        Assertions.assertEquals(0, view.size(), "size() should be 0 for an empty delegate map");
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
        Assertions.assertEquals(expectedSize, localView.size(), () -> "size() should match the delegate map size of " + expectedSize);
    }

    /**
     * Verifies that a {@code null} delegate results in a {@link NullPointerException}
     * when {@code size()} is invoked. This matches the defensive‑programming expectation
     * described in the test specification.
     */
    @Test
    void sizeWhenDelegateIsNull() {
        ConfigValueMapStringView nullDelegateView = new ConfigValueMapStringView(null, "test", 1);
        Assertions.assertThrows(NullPointerException.class, nullDelegateView::size, "size() should throw NullPointerException when the delegate map is null");
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean isEmpty() {
        return delegate.isEmpty();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Set<Map.Entry<String, ConfigValue>> entrySet() {
        if (delegate == null) {
            throw new NullPointerException("delegate map is null");
        }
        Set<Map.Entry<String, ConfigValue>> result = new HashSet<>();
        for (Map.Entry<String, String> e : delegate.entrySet()) {
            result.add(new java.util.AbstractMap.SimpleEntry<>(e.getKey(), new ConfigValue(e.getValue())));
        }
        return Collections.unmodifiableSet(result);
    }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Collection<ConfigValue> values() {
//         if (delegate == null) {
//             throw new NullPointerException("delegate map is null");
//         }
//         List<ConfigValue> list = new ArrayList<>(delegate.size());
//         for (String v : delegate.values()) {
//             list.add(new ConfigValue(v));
//         }
//         return Collections.unmodifiableList(list);
//     }
}