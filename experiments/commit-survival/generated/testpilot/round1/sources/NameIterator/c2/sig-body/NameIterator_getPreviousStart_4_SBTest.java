package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getPreviousStart_4_SBTest {

    @Test
    public void testGetPreviousStart() {
        // Simple dotted name – expect start of the last segment ("baz")
        NameIterator dotted = new NameIterator("foo.bar.baz");
        int startDotted = dotted.getPreviousStart();
        assertEquals("Start index of last segment in 'foo.bar.baz' should be 8", 8, startDotted);

        // Name without any delimiter – the whole name is a single segment, start should be 0
        NameIterator single = new NameIterator("single");
        int startSingle = single.getPreviousStart();
        assertEquals("Start index of the only segment in 'single' should be 0", 0, startSingle);

        // Hyphen‑delimited name – also supported as a segment delimiter
        NameIterator hyphenated = new NameIterator("alpha-beta-gamma");
        int startHyphenated = hyphenated.getPreviousStart();
        // "gamma" starts after the second hyphen (index 11)
        assertEquals("Start index of last segment in 'alpha-beta-gamma' should be 11", 11, startHyphenated);
    }
}
