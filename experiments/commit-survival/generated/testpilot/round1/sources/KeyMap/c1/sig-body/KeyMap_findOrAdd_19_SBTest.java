package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the {@code KeyMap#findOrAdd(NameIterator, StringBuilder)} method.
 */
public class KeyMap_findOrAdd_19_SBTest {

    /**
     * A very small {@code NameIterator} implementation that works on a list of
     * string segments. It does not depend on any internal SmallRye Config code,
     * making the test self‑contained.
     */
    static class SimpleNameIterator implements NameIterator {
        private final List<String> segments;
        private int index = 0; // points to the next segment to be read

        SimpleNameIterator(List<String> segments) {
            this.segments = segments;
        }

        @Override
        public boolean hasNext() {
            return index < segments.size();
        }

        @Override
        public CharSequence getNextSegment(StringBuilder sb) {
            sb.append(segments.get(index));
            return sb;
        }

        @Override
        public void next() {
            if (hasNext()) {
                index++;
            }
        }

        @Override
        public void previous() {
            if (index > 0) {
                index--;
            }
        }
    }

    @Test
    public void testFindOrAdd() {
        // --- arrange ---------------------------------------------------------
        // Create a mock hierarchy: root -> child1 -> child2
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> child1 = Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> child2 = Mockito.mock(KeyMap.class, Mockito.CALLS_REAL_METHODS);

        // Stub getNext to walk the hierarchy
        Mockito.when(root.getNext("first")).thenReturn(child1);
        Mockito.when(child1.getNext("second")).thenReturn(child2);
        // child2.getNext is never called because the iterator will be exhausted

        // NameIterator that will supply two segments: "first" and "second"
        SimpleNameIterator realIter = new SimpleNameIterator(Arrays.asList("first", "second"));
        NameIterator iter = Mockito.spy(realIter);

        StringBuilder sb = new StringBuilder();

        // --- act -------------------------------------------------------------
        KeyMap<Object> result = root.findOrAdd(iter, sb);

        // --- assert ----------------------------------------------------------
        // The deepest map (child2) should be returned
        assertThat(result, is(sameInstance(child2)));

        // The StringBuilder must be cleared after each recursion step
        assertThat(sb.length(), is(0));

        // Verify that getNext was called with the expected segment values
        Mockito.verify(root).getNext("first");
        Mockito.verify(child1).getNext("second");

        // previous() must be called once for each recursion level (2 levels)
        Mockito.verify(iter, Mockito.times(2)).previous();

        // The iterator should be back at the start after the whole operation
        assertThat(iter.hasNext(), is(true));
        sb.setLength(0);
        iter.getNextSegment(sb);
        assertThat(sb.toString(), is("first"));
    }
}
