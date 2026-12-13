package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests for {@link NameIterator#appendTo(StringBuilder)}.
 */
public class NameIterator_appendTo_21_STest {

    @Test
    public void testAppendTo() {
        // Create an iterator for a simple dotted name
        NameIterator iterator = new NameIterator("first.second.third");

        // ---- first segment -------------------------------------------------
        assertTrue("Iterator should have a first element", iterator.hasNext());
        iterator.next();                                 // moves to "first"
        String first = iterator.getCurrent();            // retrieve current segment
        assertEquals("first", first);

        StringBuilder sb = new StringBuilder();
        iterator.appendTo(sb);                           // append current segment
        assertThat("appendTo should write the current segment", sb.toString(), equalTo("first"));

        // ---- second segment ------------------------------------------------
        sb.setLength(0);                                  // clear the builder
        assertTrue("Iterator should have a second element", iterator.hasNext());
        iterator.next();                                 // moves to "second"
        String second = iterator.getCurrent();           // retrieve current segment
        assertEquals("second", second);

        iterator.appendTo(sb);
        assertThat("appendTo should write the second segment", sb.toString(), equalTo("second"));

        // ---- third segment -------------------------------------------------
        sb.setLength(0);
        assertTrue("Iterator should have a third element", iterator.hasNext());
        iterator.next();                                 // moves to "third"
        String third = iterator.getCurrent();            // retrieve current segment
        assertEquals("third", third);

        iterator.appendTo(sb);
        assertThat("appendTo should write the third segment", sb.toString(), equalTo("third"));

        // ---- end of iteration ---------------------------------------------
        assertFalse("Iterator should be exhausted now", iterator.hasNext());
    }
}
