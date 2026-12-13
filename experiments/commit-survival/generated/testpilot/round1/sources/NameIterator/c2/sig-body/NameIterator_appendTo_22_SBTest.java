package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class NameIterator_appendTo_22_SBTest {

    @Test
    public void testAppendTo() {
        // Create a real NameIterator – the actual name does not matter because we will stub the
        // getAllPreviousSegments() method to return a deterministic value.
        NameIterator iterator = Mockito.spy(new NameIterator("dummy"));

        // Stub the protected/private method that appendTo relies on.
        Mockito.doReturn("segment1.segment2").when(iterator).getAllPreviousSegments();

        // Execute the method under test.
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);

        // Verify that the StringBuilder now contains exactly the stubbed string.
        assertEquals("segment1.segment2", sb.toString());
    }
}
