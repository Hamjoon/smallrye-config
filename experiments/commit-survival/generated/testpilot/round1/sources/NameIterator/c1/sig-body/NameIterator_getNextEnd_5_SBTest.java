package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class NameIterator_getNextEnd_5_SBTest {

    @Test
    public void testGetNextEnd() {
        // Create a mock that calls real methods for getNextEnd()
        NameIterator iterator = mock(NameIterator.class, CALLS_REAL_METHODS);

        // Stub the iteration helpers to simulate a name where the delimiter is at position 2
        when(iterator.initIteration()).thenReturn(0);

        when(iterator.nextPos(anyInt())).thenAnswer(invocation -> {
            int cookie = invocation.getArgument(0);
            // move one step forward each call
            return cookie + 1;
        });

        when(iterator.isSegmentDelimiter(anyInt())).thenAnswer(invocation -> {
            int cookie = invocation.getArgument(0);
            // declare position 2 as the segment delimiter
            return cookie == 2;
        });

        when(iterator.getPosition(anyInt())).thenAnswer(invocation -> invocation.getArgument(0));

        // Execute the method under test
        int end = iterator.getNextEnd();

        // Verify that the method correctly identified the delimiter at position 2
        assertEquals(2, end);
    }
}
