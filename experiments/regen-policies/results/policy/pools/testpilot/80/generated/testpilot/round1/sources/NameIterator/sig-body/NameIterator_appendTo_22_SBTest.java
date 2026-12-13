package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link NameIterator#appendTo(StringBuilder)}.
 */
public class NameIterator_appendTo_22_SBTest {

    @Test
    public void testAppendTo() {
        // Arrange: create a mock that calls real methods but returns a known value for getAllPreviousSegments()
        NameIterator iterator = Mockito.mock(NameIterator.class, Mockito.CALLS_REAL_METHODS);
        Mockito.when(iterator.getAllPreviousSegments()).thenReturn("segment1.segment2");

        StringBuilder sb = new StringBuilder("prefix-");

        // Act: invoke the method under test
        iterator.appendTo(sb);

        // Assert: the StringBuilder should contain the original prefix followed by the stubbed segment string
        assertThat(sb.toString(), Matchers.equalTo("prefix-segment1.segment2"));
    }
}
