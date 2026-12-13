package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_SBUTest {

    @Test
    public void testToString() {
        // Simple property name
        PropertyName simple = new PropertyName("my.prop");
        assertEquals("my.prop", simple.toString());

        // Property name containing hyphens and underscores
        PropertyName complex = new PropertyName("my-config_value");
        assertEquals("my-config_value", complex.toString());

        // Empty property name (edge case)
        PropertyName empty = new PropertyName("");
        assertEquals("", empty.toString());
    }
}
