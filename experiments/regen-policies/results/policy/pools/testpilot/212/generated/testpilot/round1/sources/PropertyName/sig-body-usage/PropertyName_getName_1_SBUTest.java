package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // Arrange: create a PropertyName instance with a known name
        String expectedName = "my.custom.property";
        PropertyName propertyName = PropertyName.of(expectedName);

        // Act: retrieve the name via getName()
        String actualName = propertyName.getName();

        // Assert: the returned name should match the original
        assertEquals("PropertyName#getName() should return the original name",
                     expectedName, actualName);
    }
}
