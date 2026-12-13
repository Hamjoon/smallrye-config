package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_STest {

    @Test
    public void testNextSegmentEqualsPositivePath() {
        NameIterator it = new NameIterator("alpha.beta.gamma");

        // first segment matches and is consumed
        assertTrue("first segment should match 'alpha'", it.nextSegmentEquals("alpha"));

        // subsequent segments can be obtained via nextSegment()
        assertEquals("second segment should be 'beta'", "beta", it.nextSegment());
        assertEquals("third segment should be 'gamma'", "gamma", it.nextSegment());

        // after the last segment the iterator returns null
        assertNull("no more segments should be available", it.nextSegment());
    }

    @Test
    public void testNextSegmentEqualsNegativePath() {
        NameIterator it = new NameIterator("one.two");

        // first segment does not match – iterator must stay on the same segment
        assertFalse("first segment does not match 'three'", it.nextSegmentEquals("three"));

        // still positioned on the first segment
        assertTrue("still at first segment, should match 'one'", it.nextSegmentEquals("one"));

        // now positioned on the second segment
        assertTrue("now at second segment, should match 'two'", it.nextSegmentEquals("two"));

        // no more segments left
        assertFalse("no more segments left", it.nextSegmentEquals("extra"));
    }

    @Test
    public void testSingleSegmentName() {
        NameIterator it = new NameIterator("single");

        // the only segment matches
        assertTrue("single segment should match itself", it.nextSegmentEquals("single"));

        // after consumption there are no further segments
        assertFalse("no further segments", it.nextSegmentEquals("single"));
    }
}
