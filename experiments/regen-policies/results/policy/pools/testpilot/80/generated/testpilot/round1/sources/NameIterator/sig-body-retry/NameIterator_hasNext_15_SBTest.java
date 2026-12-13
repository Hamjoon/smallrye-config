package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_hasNext_15_SBTest {

    @Test
    public void testHasNext() {
        // Empty name – hasNext should be true for the single empty token,
        // and false after that token has been consumed
        NameIterator emptyIter = new NameIterator("");
        assertTrue("hasNext() should be true for empty name (single empty token)", emptyIter.hasNext());
        emptyIter.next(); // consume the empty token
        assertFalse("hasNext() should be false after the empty token has been consumed", emptyIter.hasNext());

        // Single‑character name – true before next(), false after
        NameIterator singleIter = new NameIterator("x");
        assertTrue("hasNext() should be true before consuming the only character", singleIter.hasNext());
        singleIter.next(); // consume the only character
        assertFalse("hasNext() should be false after the only character has been consumed", singleIter.hasNext());

        // Multi‑character name – true until all characters are consumed
        NameIterator multiIter = new NameIterator("abc");
        // Initially there are characters left
        assertTrue("hasNext() should be true at start for \"abc\"", multiIter.hasNext());

        // Consume first character
        multiIter.next();
        assertTrue("hasNext() should still be true after one character", multiIter.hasNext());

        // Consume second character
        multiIter.next();
        assertTrue("hasNext() should still be true after two characters", multiIter.hasNext());

        // Consume third (last) character
        multiIter.next();
        assertFalse("hasNext() should be false after all characters are consumed", multiIter.hasNext());
    }
}
