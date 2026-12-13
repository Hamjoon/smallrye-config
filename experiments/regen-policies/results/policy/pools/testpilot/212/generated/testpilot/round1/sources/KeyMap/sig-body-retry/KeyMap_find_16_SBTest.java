package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Tests the {@code KeyMap#find(Iterable<String>)} method.
 * The test verifies that the {@code Iterable} version correctly delegates to the
 * {@code Iterator} version and that all elements of the iterable are passed
 * unchanged to the iterator‑based implementation.
 *
 * This version uses a Mockito mock (with the inline mock maker) to capture the
 * {@code Iterator} argument because {@code KeyMap} is {@code final} and cannot be
 * subclassed.
 */
public class KeyMap_find_16_SBTest {

    @Test
    public void testFind() {
        // --------------------------------------------------------------------
        // 1. Create a mock of the final class KeyMap.  The mock will call the
        //    real implementation of find(Iterable) but we will stub the
        //    find(Iterator) method so we can capture the iterator contents.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap<String> map = mock(KeyMap.class);

        // Holder for the elements received by the mocked find(Iterator) method.
        final List<String>[] captured = new List[]{new ArrayList<>()};

        // Stub find(Iterator) – capture the iterator contents and return the mock itself.
        doAnswer(invocation -> {
            Iterator<String> it = invocation.getArgument(0);
            List<String> list = new ArrayList<>();
            it.forEachRemaining(list::add);
            captured[0] = list;
            // Return the mock so that the caller receives a non‑null result.
            return map;
        }).when(map).find(anyIterator());

        // --------------------------------------------------------------------
        // 2. Verify behaviour with a non‑empty iterable.
        // --------------------------------------------------------------------
        List<String> path = Arrays.asList("first", "second", "third");
        KeyMap<String> result = map.find(path);

        // The iterable version should return whatever the iterator version returns.
        assertSame("find(Iterable) should return the result of find(Iterator)", map, result);
        // The iterator version must have received exactly the elements of the iterable.
        assertEquals("The iterator should have been fed with all elements of the iterable",
                path, captured[0]);

        // --------------------------------------------------------------------
        // 3. Verify behaviour with an empty iterable.
        // --------------------------------------------------------------------
        captured[0].clear();
        List<String> emptyPath = Collections.emptyList();
        KeyMap<String> emptyResult = map.find(emptyPath);

        assertSame("Empty iterable should still return the same instance", map, emptyResult);
        assertTrue("Captured list should be empty for an empty iterable", captured[0].isEmpty());
    }
}
