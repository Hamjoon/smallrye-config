package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_appendTo_22_STest {

    @Test
    public void testAppendTo() {
        // The name contains the three typical delimiters used by SmallRye Config:
        // hyphen '-', dot '.' and underscore '_' . The iterator should split the name
        // into the four logical parts: "foo", "bar", "baz", "qux".
        NameIterator iterator = new NameIterator("foo-bar.baz_qux");

        StringBuilder sb = new StringBuilder();

        // Append each part to the StringBuilder while iterating.
        // The iterator starts *before* the first segment, therefore we must call
        // next() first to move to the current segment before appending it.
        while (iterator.hasNext()) {
            iterator.next();          // advance to the next segment
            iterator.appendTo(sb);    // append the current segment
        }

        // After processing all segments the builder must contain the concatenation
        // of the individual parts without any delimiters.
        assertEquals("foobarbazqux", sb.toString());
    }
}
