package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_equals_1_STest {

    @Test
    public void testEquals() {
        // same instance
        PropertyName name1 = PropertyName.of("my.prop");
        assertTrue("An object must be equal to itself", name1.equals(name1));

        // equal content, different instances
        PropertyName name2 = PropertyName.of("my.prop");
        assertTrue("Two PropertyName objects with the same logical name must be equal", name1.equals(name2));
        assertTrue("Equality must be symmetric", name2.equals(name1));

        // different logical names
        PropertyName name3 = PropertyName.of("other.prop");
        assertFalse("PropertyName objects with different names must not be equal", name1.equals(name3));

        // comparison with null
        assertFalse("PropertyName must not be equal to null", name1.equals(null));

        // comparison with an object of another type
        assertFalse("PropertyName must not be equal to an object of a different class", name1.equals("my.prop"));
    }
}
