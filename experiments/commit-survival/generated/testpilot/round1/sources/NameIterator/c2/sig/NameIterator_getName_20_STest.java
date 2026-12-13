package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class NameIterator_getName_20_STest {

    @Test
    public void testGetName() {
        // Simple name without any separators
        NameIterator simple = new NameIterator("example");
        assertEquals("example", simple.getName());

        // Name containing dot separators – getName should return the first segment
        NameIterator dotted = new NameIterator("first.second.third");
        assertEquals("first", dotted.getName());

        // Name containing underscore separators – getName should return the first segment
        NameIterator underscored = new NameIterator("alpha_beta_gamma");
        assertEquals("alpha", underscored.getName());
    }
}
