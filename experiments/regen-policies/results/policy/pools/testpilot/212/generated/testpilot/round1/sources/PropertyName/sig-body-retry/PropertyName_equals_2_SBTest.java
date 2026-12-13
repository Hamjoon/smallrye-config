package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true (reflexive)
        PropertyName p1 = new PropertyName("my.prop");
        assertTrue(p1.equals(p1));

        // different instances with identical logical name – should be true
        PropertyName p2 = new PropertyName("my.prop");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // different logical name – should be false
        PropertyName p3 = new PropertyName("other.prop");
        assertFalse(p1.equals(p3));
        assertFalse(p3.equals(p1));

        // null argument – should be false
        assertFalse(p1.equals(null));

        // argument of a different type – should be false
        assertFalse(p1.equals("my.prop"));
    }
}
