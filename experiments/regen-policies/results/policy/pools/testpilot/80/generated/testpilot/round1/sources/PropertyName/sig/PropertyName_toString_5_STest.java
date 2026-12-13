package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_toString_5_STest {

    @Test
    public void testToString() {
        // Simple dot‑separated name
        PropertyName dotName = PropertyName.of("my.prop.name");
        assertEquals("my.prop.name", dotName.toString());

        // Underscore‑separated name
        PropertyName underscoreName = PropertyName.of("my_prop_name");
        assertEquals("my_prop_name", underscoreName.toString());

        // Mixed separators
        PropertyName mixedName = PropertyName.of("my.prop_name");
        assertEquals("my.prop_name", mixedName.toString());

        // Single segment name
        PropertyName single = PropertyName.of("single");
        assertEquals("single", single.toString());

        // Empty name (if the API permits it)
        PropertyName empty = PropertyName.of("");
        assertEquals("", empty.toString());
    }
}
