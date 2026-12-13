package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.KeyMap.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class KeyMap_find_14_SBTest {

    @Test
    public void testFind() {
        // -------------------------------------------------
        // Scenario 1 – a matching segment returns the child KeyMap
        // -------------------------------------------------
        // root map and a child map
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = Mockito.spy(new KeyMap<>());
        @SuppressWarnings("unchecked")
        KeyMap<Object> child = new KeyMap<>();

        // stub findOrDefault on the root to return the child when the segment is "foo"
        doReturn(child).when(root).findOrDefault("foo");
        // any other segment should return null (default behaviour of the spy)

        // mock NameIterator that will iterate over a single segment "foo"
        NameIterator ni = mock(NameIterator.class);
        // first call to hasNext() -> true, second call (inside child.find) -> false
        when(ni.hasNext()).thenReturn(true, false);
        // getNextSegment appends the segment to the supplied StringBuilder and returns it
        when(ni.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("foo");
            return sb;
        });
        // ni.next() does nothing (just advance the iterator)
        doNothing().when(ni).next();

        StringBuilder sb = new StringBuilder();

        // invoke the method under test
        KeyMap<Object> result = root.find(ni, sb);

        // the result should be the child map
        assertSame("The find method should return the child KeyMap when the segment matches",
                child, result);

        // -------------------------------------------------
        // Scenario 2 – an empty segment causes the method to return null
        // -------------------------------------------------
        // reset the StringBuilder for the next scenario
        sb.setLength(0);

        // mock a new NameIterator that yields an empty segment
        NameIterator emptySegIter = mock(NameIterator.class);
        when(emptySegIter.hasNext()).thenReturn(true);
        when(emptySegIter.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            // do not append anything – the segment stays empty
            return invocation.getArgument(0);
        });
        // next() is irrelevant here because the method should return null before it is called
        doNothing().when(emptySegIter).next();

        // invoke find on the same root with the empty‑segment iterator
        KeyMap<Object> emptyResult = root.find(emptySegIter, sb);

        // the result must be null because the segment is empty
        assertNull("The find method should return null when the next segment is empty", emptyResult);
    }
}
