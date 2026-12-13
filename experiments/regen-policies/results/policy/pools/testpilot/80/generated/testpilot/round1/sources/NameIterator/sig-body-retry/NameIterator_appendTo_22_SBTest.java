package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NameIterator#appendTo(StringBuilder)}.
 */
public class NameIterator_appendTo_22_SBTest {

    @Test
    public void testAppendTo() {
        // Arrange: create a real NameIterator instance with a known name
        NameIterator iterator = NameIterator.of("segment1.segment2");

        StringBuilder sb = new StringBuilder("prefix-");

        // Act: invoke the method under test
        iterator.appendTo(sb);

        // Assert: the StringBuilder should contain the original prefix followed by the iterator's name
        assertThat(sb.toString(), Matchers.equalTo("prefix-segment1.segment2"));
    }
}
