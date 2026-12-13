package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class NameIterator_getName_20_SBUTest {

    @Test
    public void testGetName() {
        // regular name
        String name = "my.prop.name";
        NameIterator iterator = new NameIterator(name);
        assertEquals("The name returned should match the original", name, iterator.getName());

        // empty name
        NameIterator emptyIter = new NameIterator("");
        assertEquals("Empty name should be returned unchanged", "", emptyIter.getName());

        // name with special characters
        String special = "a-b_c.d$e";
        NameIterator specialIter = new NameIterator(special);
        assertEquals("Names containing special characters must be preserved", special, specialIter.getName());
    }
}
