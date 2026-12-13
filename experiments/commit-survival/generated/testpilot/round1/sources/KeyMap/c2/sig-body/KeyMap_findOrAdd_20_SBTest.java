package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class KeyMap_findOrAdd_20_SBTest {

    @Test
    public void testFindOrAdd() {
        // ----- case 1: empty iterator returns the same instance -----
        Iterator<String> emptyIter = Collections.emptyIterator();
        @SuppressWarnings("unchecked")
        KeyMap<Object> rootEmpty = mock(KeyMap.class, CALLS_REAL_METHODS);
        // real method should return 'this' when iterator is empty
        assertSame("Empty iterator should return the same KeyMap instance",
                rootEmpty, rootEmpty.findOrAdd(emptyIter));

        // ----- case 2: non‑empty iterator traverses the map correctly -----
        List<String> segments = Arrays.asList("first", "second");
        Iterator<String> iter = segments.iterator();

        @SuppressWarnings("unchecked")
        KeyMap<Object> root = mock(KeyMap.class, CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> level1 = mock(KeyMap.class, CALLS_REAL_METHODS);
        @SuppressWarnings("unchecked")
        KeyMap<Object> level2 = mock(KeyMap.class, CALLS_REAL_METHODS);

        // stub getNext to return the next level
        when(root.getNext("first")).thenReturn(level1);
        when(level1.getNext("second")).thenReturn(level2);
        // level2 does not need a stub for getNext – it should never be called

        // invoke the method under test
        KeyMap<Object> result = root.findOrAdd(iter);

        // verify the traversal result
        assertSame("The final KeyMap returned should be the deepest level (level2)",
                level2, result);

        // verify interactions
        verify(root, times(1)).getNext("first");
        verify(level1, times(1)).getNext("second");
        verify(level2, never()).getNext(anyString());
    }
}
