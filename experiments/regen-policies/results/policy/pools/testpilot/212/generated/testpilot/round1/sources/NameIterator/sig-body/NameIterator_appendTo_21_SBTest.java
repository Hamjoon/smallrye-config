package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;
import org.mockito.Answers;

public class NameIterator_appendTo_21_SBTest {

    @Test
    public void testAppendTo() {
        // Create a mock NameIterator that calls real methods but allows us to stub getAllPreviousSegments()
        NameIterator iterator = mock(NameIterator.class, withSettings().defaultAnswer(Answers.CALLS_REAL_METHODS));

        // Stub the method that appendTo relies on
        when(iterator.getAllPreviousSegments()).thenReturn("my.segment");

        // Prepare a StringBuilder and invoke the method under test
        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);

        // Verify that the StringBuilder now contains the stubbed string
        assertThat(sb.toString(), Matchers.is("my.segment"));
    }
}
