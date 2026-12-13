package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: define the expected property name
        String expected = "my.sample.property";

        // Act: create a PropertyName instance using the public factory method
        PropertyName propertyName = PropertyName.of(expected);

        // Assert: the instance is not null and getName() returns the original string
        assertNotNull("PropertyName instance should not be null", propertyName);
        assertEquals("getName() should return the original property name", expected, propertyName.getName());
    }
}
