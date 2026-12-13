package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Fixed test for {@link NameIterator#getPreviousSegment()}.
 *
 * <p>The original test called {@code getPreviousSegment()} on a freshly created {@code NameIterator}
 * which caused a {@code NoSuchElementException} because the iterator had not been advanced yet.
 * The contract of {@code NameIterator} requires the iterator to be positioned at the end of the
 * name (i.e. after the last {@code nextSegment()} call) before {@code getPreviousSegment()} can be
 * used. This test now iterates to the end of the name first and then checks the returned segment.</p>
 */
public class NameIterator_getPreviousSegment_12_SBTest {

    /**
     * Helper that walks the iterator to the end (exhausts all segments) and then returns
     * the result of {@code getPreviousSegment()}.
     *
     * @param it the iterator to consume
     * @return the previous segment after the iterator has reached the end
     */
    private static String getLastSegment(NameIterator it) {
        // Consume all segments – this positions the iterator after the last segment.
        while (it.hasNext()) {
            it.nextSegment();
        }
        // Now it is safe to call getPreviousSegment().
        return it.getPreviousSegment();
    }

    @Test
    public void testGetPreviousSegment() {
        // Simple multi‑segment name – should return the last segment.
        NameIterator it1 = new NameIterator("foo.bar.baz");
        assertEquals("baz", getLastSegment(it1));

        // Single segment – the whole name is returned.
        NameIterator it2 = new NameIterator("single");
        assertEquals("single", getLastSegment(it2));

        // Empty name – should return an empty string.
        NameIterator it3 = new NameIterator("");
        assertEquals("", getLastSegment(it3));

        // Name with a leading delimiter – the last segment is still the trailing part.
        NameIterator it4 = new NameIterator(".leading");
        assertEquals("leading", getLastSegment(it4));

        // Name with a trailing delimiter – the segment after the last delimiter is empty.
        NameIterator it5 = new NameIterator("trailing.");
        assertEquals("", getLastSegment(it5));

        // Name with consecutive delimiters – the last non‑empty segment is returned.
        NameIterator it6 = new NameIterator("a..b");
        assertEquals("b", getLastSegment(it6));

        // Verify that repeated calls do not change the result (method is stateless).
        NameIterator it7 = new NameIterator("x.y");
        assertEquals("y", getLastSegment(it7));
        // Calling again on a fresh iterator should give the same result.
        assertEquals("y", getLastSegment(new NameIterator("x.y")));
    }
}
