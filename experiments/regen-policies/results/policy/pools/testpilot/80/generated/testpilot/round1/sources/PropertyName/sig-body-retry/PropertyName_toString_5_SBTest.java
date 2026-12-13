package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_SBTest {

    @Test
    public void testToString() {
        // Simple property name
        PropertyName simple = new PropertyName("my.prop");
        assertEquals("my.prop", simple.toString());

        // Empty property name
        PropertyName empty = new PropertyName("");
        assertEquals("", empty.toString());

        // Property name with mixed characters
        PropertyName complex = new PropertyName("complex-name_123");
        assertEquals("complex-name_123", complex.toString());
    }
}
