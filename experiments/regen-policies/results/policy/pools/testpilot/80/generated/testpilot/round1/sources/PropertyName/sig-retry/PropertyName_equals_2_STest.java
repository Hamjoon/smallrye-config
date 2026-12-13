package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEquals() {
        // same instance
        PropertyName pnA = new PropertyName("my.prop");
        assertTrue(pnA.equals(pnA));

        // equal objects with identical original strings
        PropertyName pnB = new PropertyName("my.prop");
        assertTrue(pnA.equals(pnB));
        assertTrue(pnB.equals(pnA));

        // equal objects with different but equivalent representations
        PropertyName pnC = new PropertyName("my-prop"); // hyphen should be treated like dot
        assertTrue(pnA.equals(pnC));
        assertTrue(pnC.equals(pnA));

        // different property names
        PropertyName pnD = new PropertyName("other.prop");
        assertFalse(pnA.equals(pnD));
        assertFalse(pnD.equals(pnA));

        // comparison with null
        assertFalse(pnA.equals(null));

        // comparison with an object of another type
        assertFalse(pnA.equals("my.prop"));
    }
}
