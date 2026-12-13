package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_STest {

    @Test
    public void testGetName() {
        // Simple name without any separators
        NameIterator simple = new NameIterator("example");
        // getName() returns the whole name as supplied to the iterator
        assertEquals("example", simple.getName());

        // Name containing dot separators – getName should return the full name,
        // not just the first segment
        NameIterator dotted = new NameIterator("first.second.third");
        assertEquals("first.second.third", dotted.getName());

        // Name containing underscore separators – getName should also return the full name
        NameIterator underscored = new NameIterator("alpha_beta_gamma");
        assertEquals("alpha_beta_gamma", underscored.getName());
    }
}
