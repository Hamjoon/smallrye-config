package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_6_SBTest {

    @Test
    public void testToString() {
        // simple dot‑separated name
        PropertyName simple = new PropertyName("my.prop");
        assertEquals("my.prop", simple.toString());

        // empty name (edge case)
        PropertyName empty = new PropertyName("");
        assertEquals("", empty.toString());

        // name with mixed characters
        PropertyName complex = new PropertyName("some-complex_name123");
        assertEquals("some-complex_name123", complex.toString());
    }
}
