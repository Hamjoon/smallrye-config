package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_1_STest {

    @Test
    public void testEquals() {
        // same instance
        PropertyName pnA = new PropertyName("my.prop");
        assertTrue(pnA.equals(pnA));

        // equal content, different instances
        PropertyName pnB = new PropertyName("my.prop");
        assertTrue(pnA.equals(pnB));
        assertTrue(pnB.equals(pnA));

        // different content
        PropertyName pnC = new PropertyName("my.other");
        assertFalse(pnA.equals(pnC));
        assertFalse(pnC.equals(pnA));

        // null comparison
        assertFalse(pnA.equals(null));

        // comparison with different type
        assertFalse(pnA.equals("my.prop"));
    }
}
