package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_1_SBTest {

    @Test
    public void testEquals() {
        // same instance
        PropertyName pnSame = new PropertyName("my.prop");
        assertTrue(pnSame.equals(pnSame));

        // equal names, different instances
        PropertyName pn1 = new PropertyName("my.prop");
        PropertyName pn2 = new PropertyName("my.prop");
        assertTrue(pn1.equals(pn2));
        assertTrue(pn2.equals(pn1));

        // different names
        PropertyName pnDiff = new PropertyName("other.prop");
        assertFalse(pn1.equals(pnDiff));

        // null comparison
        assertFalse(pn1.equals(null));

        // different class comparison
        assertFalse(pn1.equals("my.prop"));
    }
}
