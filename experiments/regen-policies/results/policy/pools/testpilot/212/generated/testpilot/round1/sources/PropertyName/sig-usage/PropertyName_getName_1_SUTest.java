package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_SUTest {

    @Test
    public void testGetName() {
        // Arrange: create a PropertyName instance with a known name
        String expectedName = "my.test.property";
        PropertyName propertyName = new PropertyName(expectedName);

        // Act: retrieve the name via getName()
        String actualName = propertyName.getName();

        // Assert: the returned name must be exactly the one supplied at construction
        assertEquals("PropertyName#getName() should return the original property name",
                     expectedName, actualName);
    }
}
