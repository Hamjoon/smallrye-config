package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 */
public class KeyMap_findOrAdd_19_SBTest {

    @Test
    public void testFindOrAdd() {
        // ----- Arrange -------------------------------------------------------
        // Mock a NameIterator that will provide a single segment "a"
        NameIterator ni = Mockito.mock(NameIterator.class);
        StringBuilder sb = new StringBuilder();

        // First call to hasNext() returns true (there is a segment), second call false
        Mockito.when(ni.hasNext()).thenReturn(true, false);

        // getNextSegment appends the segment to the supplied StringBuilder and returns it
        Mockito.when(ni.getNextSegment(Mockito.any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder b = invocation.getArgument(0);
            b.append("a");
            return b;
        });

        // next() and previous() are no‑ops for the purpose of this test
        Mockito.doNothing().when(ni).next();
        Mockito.doNothing().when(ni).previous();

        // Mock the child KeyMap that should be returned after recursion
        @SuppressWarnings("unchecked")
        KeyMap<Object> child = Mockito.mock(KeyMap.class);
        // When the child receives findOrAdd with no further segments it returns itself
        Mockito.when(child.findOrAdd(Mockito.eq(ni), Mockito.eq(sb))).thenReturn(child);

        // Create a real KeyMap instance and spy it so we can stub getNext(...)
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = Mockito.spy(new KeyMap<>());
        // Stub getNext("a") to return the mocked child map
        Mockito.doReturn(child).when(root).getNext("a");

        // ----- Act -----------------------------------------------------------
        KeyMap<Object> result = root.findOrAdd(ni, sb);

        // ----- Assert --------------------------------------------------------
        // The method should return the child map
        assertSame("findOrAdd should return the child map", child, result);
        // The StringBuilder must be cleared after the recursive call
        assertEquals("StringBuilder should be cleared after recursion", 0, sb.length());
        // Verify that the iterator's previous() method was called in the finally block
        Mockito.verify(ni).previous();
    }
}
