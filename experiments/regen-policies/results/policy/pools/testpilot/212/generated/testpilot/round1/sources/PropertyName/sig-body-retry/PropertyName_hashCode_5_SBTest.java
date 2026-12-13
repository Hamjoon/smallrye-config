package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Two PropertyName instances with the same logical name must be equal
        PropertyName nameA = new PropertyName("my.property");
        PropertyName nameB = new PropertyName("my.property");

        // Equality contract
        assertEquals("PropertyName instances with the same name should be equal", nameA, nameB);

        // Hash code must be consistent across multiple invocations
        int firstHash = nameA.hashCode();
        assertEquals("Hash code should be stable across calls", firstHash, nameA.hashCode());

        // Equal objects must have the same hash code
        assertEquals("Equal PropertyName instances must have identical hash codes", firstHash, nameB.hashCode());

        // Different logical names should (very likely) produce different hash codes
        PropertyName nameC = new PropertyName("different.property");
        assertNotEquals("Different PropertyName instances should have different hash codes", firstHash,
                nameC.hashCode());
    }
}
