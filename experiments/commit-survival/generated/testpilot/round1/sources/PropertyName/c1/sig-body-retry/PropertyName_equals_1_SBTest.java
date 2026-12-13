package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_1_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true
        PropertyName p1 = new PropertyName("my.prop");
        assertTrue(p1.equals(p1));

        // different instances with the same underlying name – should be true
        PropertyName p2 = new PropertyName("my.prop");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // null – should be false
        assertFalse(p1.equals(null));

        // different class – should be false
        assertFalse(p1.equals("my.prop"));

        // different names – should be false
        PropertyName p3 = new PropertyName("other.prop");
        assertFalse(p1.equals(p3));
        assertFalse(p3.equals(p1));
    }
}
