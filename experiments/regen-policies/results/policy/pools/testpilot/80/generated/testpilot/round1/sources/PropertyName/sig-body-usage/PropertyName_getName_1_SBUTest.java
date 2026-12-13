package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Tests for {@link PropertyName#getName()}.
 */
public class PropertyName_getName_1_SBUTest {

    @Test
    public void testGetName() throws Exception {
        final String expected = "my.test.property";

        // Try to instantiate PropertyName via a public constructor taking a String.
        PropertyName propertyName;
        try {
            Constructor<PropertyName> ctor = PropertyName.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            propertyName = ctor.newInstance(expected);
        } catch (NoSuchMethodException e) {
            // If no such constructor, fall back to a static factory method named "of".
            Method factory = PropertyName.class.getDeclaredMethod("of", String.class);
            factory.setAccessible(true);
            propertyName = (PropertyName) factory.invoke(null, expected);
        }

        // Verify that getName returns the exact value supplied at creation time.
        assertEquals("PropertyName#getName() should return the original name", expected, propertyName.getName());
    }
}
