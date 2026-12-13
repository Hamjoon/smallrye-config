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

        // Use a real KeyMap instance (no spying, no private‑method stubbing)
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = new KeyMap<>();

        // ----- Act -----------------------------------------------------------
        KeyMap<Object> result = root.findOrAdd(ni, sb);

        // ----- Assert --------------------------------------------------------
        // The method should return a non‑null child map (the map created for segment "a")
        assertNotNull("findOrAdd should return a non‑null child map", result);
        assertTrue("Returned object should be a KeyMap", result instanceof KeyMap);

        // The StringBuilder must be cleared after the recursive call
        assertEquals("StringBuilder should be cleared after recursion", 0, sb.length());

        // Verify that the iterator's previous() method was called in the finally block
        Mockito.verify(ni).previous();
    }
}
