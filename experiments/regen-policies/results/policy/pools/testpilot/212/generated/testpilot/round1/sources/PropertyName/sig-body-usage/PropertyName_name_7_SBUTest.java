package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyName_name_7_SBUTest {

    @Test
    public void testName() {
        // Basic creation and non‑null check
        String input = "my.property.name";
        PropertyName pn = PropertyName.name(input);
        assertNotNull("PropertyName instance should not be null", pn);

        // The toString (or implicit CharSequence) representation must match the original name
        assertEquals("toString() should return the original name", input, pn.toString());

        // Equality: two instances created with the same string must be equal and have the same hash code
        PropertyName pnDuplicate = PropertyName.name(input);
        assertThat("Instances with identical names must be equal", pn, Matchers.equalTo(pnDuplicate));
        assertEquals("Hash codes of equal instances must match", pn.hashCode(), pnDuplicate.hashCode());

        // Inequality: a different name yields a different PropertyName
        PropertyName pnDifferent = PropertyName.name("different.property");
        assertThat("Instances with different names must not be equal", pn, Matchers.not(pnDifferent));

        // Immutability check: changing the original string reference after creation does not affect the PropertyName
        String mutable = new StringBuilder("mutable.name").toString();
        PropertyName pnMutable = PropertyName.name(mutable);
        assertEquals("PropertyName should capture the value at creation time", "mutable.name", pnMutable.toString());
    }
}
