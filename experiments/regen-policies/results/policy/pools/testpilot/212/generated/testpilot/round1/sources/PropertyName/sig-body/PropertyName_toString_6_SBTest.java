package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_6_SBTest {

    @Test
    public void testToString() {
        // simple dot‑separated name
        PropertyName simple = PropertyName.of("my.prop");
        assertEquals("my.prop", simple.toString());

        // empty name (edge case)
        PropertyName empty = PropertyName.of("");
        assertEquals("", empty.toString());

        // name with mixed characters
        PropertyName complex = PropertyName.of("some-complex_name123");
        assertEquals("some-complex_name123", complex.toString());
    }
}
