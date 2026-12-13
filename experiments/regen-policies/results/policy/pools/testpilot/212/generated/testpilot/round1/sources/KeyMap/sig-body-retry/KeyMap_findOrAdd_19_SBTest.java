package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator, StringBuilder)}.
 *
 * The original test tried to subclass {@link KeyMap}, but {@code KeyMap} is
 * {@code final} and its {@code getNext(String)} method is {@code private}.
 * This version uses a real {@code KeyMap} instance created via reflection and
 * validates the behaviour by invoking {@code findOrAdd} twice – the second
 * invocation should return the same deepest {@code KeyMap} instance that was
 * created during the first call.
 */
public class KeyMap_findOrAdd_19_SBTest {

    /**
     * Verifies that {@code findOrAdd} correctly walks the {@link NameIterator},
     * creates the nested {@link KeyMap} entries, clears the {@link StringBuilder},
     * and invokes {@code previous()} on the iterator for each recursion level.
     */
    @Test
    public void testFindOrAdd() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Create a real (final) KeyMap instance via reflection – the constructor
        // is package‑private in the library, so we make it accessible.
        Constructor<KeyMap> ctor = KeyMap.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        @SuppressWarnings("unchecked")
        KeyMap<Object> root = (KeyMap<Object>) ctor.newInstance();

        // Helper to build a mock NameIterator that iterates over the supplied
        // list of segments.
        NameIterator mockIterator(List<String> segments) {
            NameIterator ni = mock(NameIterator.class);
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

            return ni;
        }

        List<String> path = Arrays.asList("first", "second");
        NameIterator ni1 = mockIterator(path);
        StringBuilder sb = new StringBuilder("initial");

        // ----- act -----------------------------------------------------------
        KeyMap<Object> result = root.findOrAdd(ni1, sb);

        // ----- assert --------------------------------------------------------
        // The StringBuilder must be cleared after the recursive call.
        assertEquals("StringBuilder should be cleared after findOrAdd", 0, sb.length());

        // Verify iterator navigation for the first call.
        verify(ni1, times(2)).next();          // one per segment
        verify(ni1, times(2)).previous();      // one per recursion unwind
        verify(ni1, atLeast(3)).hasNext();     // two segment checks + final false

        // ----- second invocation ------------------------------------------------
        // A second call with a fresh iterator over the same path must return the
        // exact same deepest KeyMap instance (no new nodes should be created).
        NameIterator ni2 = mockIterator(path);
        StringBuilder sb2 = new StringBuilder();

        KeyMap<Object> secondResult = root.findOrAdd(ni2, sb2);
        assertSame("Second findOrAdd should return the previously created deepest KeyMap",
                result, secondResult);

        // The StringBuilder for the second call must also be cleared.
        assertEquals(0, sb2.length());

        // Verify navigation for the second call (independent of the first).
        verify(ni2, times(2)).next();
        verify(ni2, times(2)).previous();
        verify(ni2, atLeast(3)).hasNext();
    }

    // -----------------------------------------------------------------------
    // Local helper to keep the test method tidy.
    private NameIterator mockIterator(List<String> segments) {
        NameIterator ni = mock(NameIterator.class);
        AtomicInteger idx = new AtomicInteger(0);

        when(ni.hasNext()).thenAnswer(invocation -> idx.get() < segments.size());

        when(ni.getNextSegment(any(StringBuilder.class))).thenAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append(segments.get(idx.get()));
            return sb;
        });

        doAnswer(invocation -> {
            idx.incrementAndGet();
            return null;
        }).when(ni).next();

        doAnswer(invocation -> {
            idx.decrementAndGet();
            return null;
        }).when(ni).previous();

        return ni;
    }
}
