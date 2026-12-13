package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_name_6_SBTest {

    @Test
    public void testName() {
        // Arrange
        String expected = "my.prop";

        // Act
        PropertyName propertyName = PropertyName.name(expected);

        // Assert
        assertNotNull("PropertyName should not be null", propertyName);
        // The PropertyName implementation overrides toString() to return the original name
        assertEquals("The name stored in PropertyName should match the input", expected, propertyName.toString());

        // Equality checks
        PropertyName same = PropertyName.name(expected);
        PropertyName different = PropertyName.name("other.prop");

        assertEquals("Two PropertyName instances with the same underlying name should be equal", same, propertyName);
        assertNotEquals("PropertyName instances with different names should not be equal", different, propertyName);
    }
}
