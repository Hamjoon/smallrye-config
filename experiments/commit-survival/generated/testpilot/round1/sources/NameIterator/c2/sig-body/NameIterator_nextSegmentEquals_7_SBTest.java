package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_nextSegmentEquals_7_SBTest {

    @Test
    public void testNextSegmentEquals() {
        // 1. Exact match – the whole name is a single segment and matches the supplied string.
        NameIterator exactMatch = new NameIterator("alpha");
        assertTrue(exactMatch.nextSegmentEquals("alpha", 0, 5));

        // 2. Mismatching character – same length but a different character causes false.
        NameIterator mismatchChar = new NameIterator("alpha");
        assertFalse(mismatchChar.nextSegmentEquals("alphi", 0, 5));

        // 3. Segment shorter than the supplied length – delimiter encountered before the
        //    requested length is exhausted, so the method must return false.
        NameIterator shorterThanLen = new NameIterator("alpha");
        assertFalse(shorterThanLen.nextSegmentEquals("alphab", 0, 6));

        // 4. Segment longer than the supplied length – after matching the requested length,
        //    the iterator sees another character that is not a delimiter, therefore false.
        NameIterator longerThanLen = new NameIterator("alphaBeta");
        assertFalse(longerThanLen.nextSegmentEquals("alpha", 0, 5));

        // 5. Name with a delimiter – first segment matches, second does not.
        NameIterator withDelimiterMatch = new NameIterator("foo.bar");
        assertTrue(withDelimiterMatch.nextSegmentEquals("foo", 0, 3));

        NameIterator withDelimiterNoMatch = new NameIterator("foo.bar");
        assertFalse(withDelimiterNoMatch.nextSegmentEquals("bar", 0, 3));

        // 6. Leading delimiter creates an empty first segment – empty string should be considered equal.
        NameIterator leadingDelimiter = new NameIterator(".start");
        assertTrue(leadingDelimiter.nextSegmentEquals("", 0, 0));
    }
}
