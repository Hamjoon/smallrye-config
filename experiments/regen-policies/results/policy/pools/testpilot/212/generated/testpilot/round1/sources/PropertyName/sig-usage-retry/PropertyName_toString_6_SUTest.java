package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_6_SUTest {

    @Test
    public void testToString() {
        // Simple dot‑separated name
        PropertyName pn1 = new PropertyName("my.prop");
        assertEquals("my.prop", pn1.toString());

        // Hyphen‑separated name
        PropertyName pn2 = new PropertyName("my-prop");
        assertEquals("my-prop", pn2.toString());

        // Underscore‑separated name
        PropertyName pn3 = new PropertyName("my_prop");
        assertEquals("my_prop", pn3.toString());

        // Empty name should round‑trip unchanged
        PropertyName pnEmpty = new PropertyName("");
        assertEquals("", pnEmpty.toString());
    }
}
