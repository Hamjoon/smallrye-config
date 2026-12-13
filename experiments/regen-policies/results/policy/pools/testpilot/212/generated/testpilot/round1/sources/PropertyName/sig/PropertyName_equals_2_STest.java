package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_2_STest {

    @Test
    public void testEquals() {
        // Same logical name – should be equal
        PropertyName nameA = new PropertyName("my.prop");
        PropertyName nameB = new PropertyName("my.prop");
        assertTrue("Objects with the same name must be equal", nameA.equals(nameB));
        assertTrue("Equality must be symmetric", nameB.equals(nameA));

        // Different logical name – must not be equal
        PropertyName nameC = new PropertyName("my.other");
        assertFalse("Objects with different names must not be equal", nameA.equals(nameC));

        // Equality with itself – reflexive
        assertTrue("Object must be equal to itself", nameA.equals(nameA));

        // Comparison with null – must return false
        assertFalse("Object must not be equal to null", nameA.equals(null));

        // Comparison with an unrelated type – must return false
        assertFalse("Object must not be equal to an instance of another class", nameA.equals("my.prop"));
    }
}
