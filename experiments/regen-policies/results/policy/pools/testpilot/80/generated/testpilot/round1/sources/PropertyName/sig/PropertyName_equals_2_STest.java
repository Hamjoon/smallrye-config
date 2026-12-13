package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEquals() {
        // same instance
        PropertyName pnA = PropertyName.of("my.prop");
        assertTrue(pnA.equals(pnA));

        // equal objects with identical original strings
        PropertyName pnB = PropertyName.of("my.prop");
        assertTrue(pnA.equals(pnB));
        assertTrue(pnB.equals(pnA));

        // equal objects with different but equivalent representations
        PropertyName pnC = PropertyName.of("my-prop"); // hyphen should be treated like dot
        assertTrue(pnA.equals(pnC));
        assertTrue(pnC.equals(pnA));

        // different property names
        PropertyName pnD = PropertyName.of("other.prop");
        assertFalse(pnA.equals(pnD));
        assertFalse(pnD.equals(pnA));

        // comparison with null
        assertFalse(pnA.equals(null));

        // comparison with an object of another type
        assertFalse(pnA.equals("my.prop"));
    }
}
