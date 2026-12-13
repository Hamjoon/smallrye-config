package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two PropertyName instances with the same logical name
        PropertyName nameA1 = PropertyName.from("my.config.property");
        PropertyName nameA2 = PropertyName.from("my.config.property");

        // They should be equal
        assertEquals("PropertyName instances with the same name must be equal", nameA1, nameA2);

        // Their hash codes must be identical (contract of hashCode/equals)
        assertEquals("Equal PropertyName instances must have the same hashCode",
                nameA1.hashCode(), nameA2.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = nameA1.hashCode();
        for (int i = 0```java
package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_4_STest {

    @Test
    public void testHashCode() {
        // Create two PropertyName instances with the same logical name
        PropertyName nameA1 = PropertyName.from("my.config.property");
        PropertyName nameA2 = PropertyName.from("my.config.property");

        // They should be equal
        assertEquals("PropertyName instances with the same name must be equal", nameA1, nameA2);

        // Their hash codes must be identical (contract of hashCode/equals)
        assertEquals("Equal PropertyName instances must have the same hashCode",
                nameA1.hashCode(), nameA2.hashCode());

        // The hash code must be stable across multiple invocations
        int firstHash = nameA1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("hashCode must be deterministic", firstHash, nameA1.hashCode());
        }

        // Different names should (very likely) produce different hash codes
        PropertyName nameB = PropertyName.from("different.property");
        // Not a strict requirement, but a useful sanity check
        assertNotEquals("Different PropertyName instances should not share the same hashCode",
                nameA1.hashCode(), nameB.hashCode());
    }
}
