package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_SBTest {

    /**
     * Verifies that {@code findOrAdd} correctly walks the {@link NameIterator},
     * creates the nested {@link KeyMap} entries, clears the {@link StringBuilder},
     * and invokes {@code previous()} on the iterator for each recursion level.
     */
    @Test
    public void testFindOrAdd() {
        // ----- arrange -------------------------------------------------------
        // Simple concrete KeyMap implementation that stores children in a map.
        class TestKeyMap<V> extends KeyMap<V> {
            private final Map<String, KeyMap<V>> children = new HashMap<>();

            @Override
            public KeyMap<V> getNext(String seg) {
                return children.computeIfAbsent(seg, k -> new TestKeyMap<>());
            }
        }

        // Create a root map.
        TestKeyMap<Object> root = new TestKeyMap<>();

        // Mock NameIterator to iterate over two segments: "first" and "second".
        NameIterator ni = mock(NameIterator.class);
        List<String> segments = Arrays.asList("first", "second");
        AtomicInteger idx = new AtomicInteger(0);

        // hasNext() returns true while there are remaining segments.
        when(ni.hasNext()).thenAnswer(invocation -> idx.get() < segments.size());

        // getNextSegment appends the current segment to the supplied StringBuilder.
        when(ni.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append(segments.get(idx.get()));
            return sb;
        });

        // next() advances the internal index.
        doAnswer(invocation -> {
            idx.incrementAndGet();
            return null;
        }).when(ni).next();

        // previous() moves the index back.
        doAnswer(invocation -> {
            idx.decrementAndGet();
            return null;
        }).when(ni).previous();

        StringBuilder sb = new StringBuilder("initial");

        // ----- act -----------------------------------------------------------
        KeyMap<Object> result = root.findOrAdd(ni, sb);

        // ----- assert --------------------------------------------------------
        // The result should be the map corresponding to the second segment.
        KeyMap<Object> expected = root.getNext("first").getNext("second");
        assertSame("findOrAdd should return the deepest created KeyMap", expected, result);

        // The StringBuilder must be cleared after the recursive call.
        assertEquals("StringBuilder should be cleared after findOrAdd", 0, sb.length());

        // Verify iterator navigation: two calls to next() and two calls to previous().
        verify(ni, times(2)).next();
        verify(ni, times(2)).previous();
        // Verify hasNext() was consulted at least once per segment plus the final check.
        verify(ni, atLeast(3)).hasNext();
    }
}
