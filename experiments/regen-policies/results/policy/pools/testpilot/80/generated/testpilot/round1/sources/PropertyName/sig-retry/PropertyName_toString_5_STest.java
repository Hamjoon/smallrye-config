package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_STest {

    @Test
    public void testToString() {
        // Simple dot‑separated name
        PropertyName dotName = new PropertyName("my.prop.name");
        assertEquals("my.prop.name", dotName.toString());

        // Underscore‑separated name
        PropertyName underscoreName = new PropertyName("my_prop_name");
        assertEquals("my_prop_name", underscoreName.toString());

        // Mixed separators
        PropertyName mixedName = new PropertyName("my.prop_name");
        assertEquals("my.prop_name", mixedName.toString());

        // Single segment name
        PropertyName single = new PropertyName("single");
        assertEquals("single", single.toString());

        // Empty name (if the API permits it)
        PropertyName empty = new PropertyName("");
        assertEquals("", empty.toString());
    }
}
