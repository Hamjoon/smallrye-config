package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_STest {

    @Test
    public void testGetName() {
        // Simple dotted name – the iterator should return each segment in order
        NameIterator it = new NameIterator("first.second.third");
        assertEquals("first", it.getName());

        it = it.next();
        assertEquals("second", it.getName());

        it = it.next();
        assertEquals("third", it.getName());

        // Single‑segment name – getName should return the whole string
        NameIterator single = new NameIterator("single");
        assertEquals("single", single.getName());

        // Name with an indexed segment – getName should return the base name (without the index)
        NameIterator indexed = new NameIterator("list[5].item");
        assertEquals("list", indexed.getName());

        indexed = indexed.next();
        assertEquals("item", indexed.getName());
    }
}
