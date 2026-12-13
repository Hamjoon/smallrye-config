package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_SBTest {

    @Test
    public void testEquals() {
        // same instance – should be true
        PropertyName pn1 = new PropertyName("my.prop");
        assertTrue(pn1.equals(pn1));

        // different instances with identical underlying name – should be true
        PropertyName pn2 = new PropertyName("my.prop");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1)); // symmetry

        // different underlying name – should be false
        PropertyName pn3 = new PropertyName("other.prop");
        assertFalse(pn1.equals(pn3));

        // null argument – should be false
        assertFalse(pn1.equals(null));

        // argument of a different type – should be false
        Object notAPn = "my.prop";
        assertFalse(pn1.equals(notAPn));
    }
}
