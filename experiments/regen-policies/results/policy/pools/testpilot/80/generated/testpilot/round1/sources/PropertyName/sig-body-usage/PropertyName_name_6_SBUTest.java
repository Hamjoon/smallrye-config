package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyName_name_6_SBUTest {

    @Test
    public void testName() {
        // Arrange
        String expected = "server.host";

        // Act
        PropertyName propertyName = PropertyName.name(expected);

        // Assert
        assertNotNull("PropertyName should not be null", propertyName);
        // The PropertyName should represent the exact string that was passed in
        assertEquals("PropertyName string representation should match the input",
                expected, propertyName.toString());

        // Equality: two instances created with the same name should be equal
        PropertyName another = PropertyName.name(expected);
        assertEquals("Two PropertyName instances with the same name should be equal",
                propertyName, another);
        assertEquals("Hash codes of equal PropertyName instances should match",
                propertyName.hashCode(), another.hashCode());

        // Inequality: a different name yields a different PropertyName
        PropertyName different = PropertyName.name("different.name");
        assertNotEquals("PropertyName instances with different names should not be equal",
                propertyName, different);
    }
}
