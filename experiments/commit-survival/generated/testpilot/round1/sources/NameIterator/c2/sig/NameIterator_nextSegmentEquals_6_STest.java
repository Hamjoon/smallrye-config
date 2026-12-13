package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_6_STest {

    @Test
    public void testNextSegmentEquals() {
        // ----- Positive path: each call consumes a matching segment -----
        NameIterator it = new NameIterator("alpha.beta.gamma");
        assertTrue("first segment should match 'alpha'", it.nextSegmentEquals("alpha"));
        assertTrue("second segment should match 'beta'", it.nextSegmentEquals("beta"));
        assertTrue("third segment should match 'gamma'", it.nextSegmentEquals("gamma"));
        // after all segments are consumed any further call must return false
        assertFalse("no more segments, should return false", it.nextSegmentEquals("anything"));

        // ----- Negative path: a non‑matching segment must not be consumed -----
        NameIterator it2 = new NameIterator("one.two");
        assertFalse("first segment does not match 'three'", it2.nextSegmentEquals("three"));
        // iterator should still be positioned at the first segment
        assertTrue("still at first segment, should match 'one'", it2.nextSegmentEquals("one"));
        assertTrue("now at second segment, should match 'two'", it2.nextSegmentEquals("two"));
        assertFalse("no more segments left", it2.nextSegmentEquals("extra"));

        // ----- Single segment name -----
        NameIterator it3 = new NameIterator("single");
        assertTrue("single segment should match itself", it3.nextSegmentEquals("single"));
        assertFalse("no further segments", it3.nextSegmentEquals("single"));
    }
}
