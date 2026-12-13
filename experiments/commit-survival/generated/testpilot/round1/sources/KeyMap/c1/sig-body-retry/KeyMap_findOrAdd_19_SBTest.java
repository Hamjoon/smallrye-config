package io.smallrye.config;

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
    static class SimpleNameIterator implements KeyMap.NameIterator {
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
        // --------------------------------------------------- arrange
        // Use a real KeyMap instance – we do not need to mock the private
        // getNext method.
        KeyMap<Object> root = new KeyMap<>();

        // NameIterator that will supply two segments: "first" and "second"
        SimpleNameIterator realIter = new SimpleNameIterator(Arrays.asList("first", "second"));
        // Spy on the iterator so we can verify that `previous()` is invoked.
        KeyMap.NameIterator iter = Mockito.spy(realIter);

        StringBuilder sb = new StringBuilder();

        // ---------------------------------------------------- act
        KeyMap<Object> result = root.findOrAdd(iter, sb);

        // --------------------------------------------------- assert
        // The deepest map (the one created for "second") should be returned.
        assertThat(result, is(notNullValue()));
        assertThat(result, is(not(sameInstance(root))));

        // The StringBuilder must be cleared after each recursion step.
        assertThat(sb.length(), is(0));

        // Verify that `previous()` was called once for each recursion level
        // (two levels: after processing "second" and after processing "first").
        Mockito.verify(iter, Mockito.times(2)).previous();

        // The iterator should be back at the start after the whole operation.
        assertThat(iter.hasNext(), is(true));
        sb.setLength(0);
        iter.getNextSegment(sb);
        assertThat(sb.toString(), is("first"));

        // Additionally, check that the hierarchy was actually built inside the map.
        // The root should contain a child map for "first".
        KeyMap<Object> child1 = (KeyMap<Object>) root.get("first");
        assertThat(child1, is(notNullValue()));
        // That child should contain a child map for "second".
        KeyMap<Object> child2 = (KeyMap<Object>) child1.get("second");
        assertThat(child2, is(sameInstance(result)));
    }
}
