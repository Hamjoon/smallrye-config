package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_name_7_SUTest {

    @Test
    public void testName() {
        // Normal case: a non‑null string should produce a non‑null PropertyName
        String input = "my.property.name";
        PropertyName pn = PropertyName.name(input);
        assertNotNull("PropertyName should not be null for a valid input", pn);
        // The PropertyName's string representation should be equal to the original name
        assertEquals("PropertyName string representation should match the input", input, pn.toString());

        // Edge case: passing null should result in a NullPointerException
        try {
            PropertyName.name(null);
            fail("PropertyName.name(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
