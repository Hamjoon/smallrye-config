package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a PropertyName instance with a known name
        String expectedName = "my.test.property";

        // The current version of PropertyName does not provide a static factory method `of(String)`.
        // Instead, it offers a public constructor that accepts the property name directly.
        PropertyName propertyName = new PropertyName(expectedName);

        // Act: retrieve the name via getName()
        String actualName = propertyName.getName();

        // Assert: the returned name matches the one supplied at creation
        assertEquals("PropertyName#getName() should return the original name", expectedName, actualName);
    }
}
