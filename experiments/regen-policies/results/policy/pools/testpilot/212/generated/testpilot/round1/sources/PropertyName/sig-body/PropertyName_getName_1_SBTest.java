package io.smallrye.config;

import io.smallrye.config.PropertyName;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class PropertyName_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a PropertyName with a known value
        String expected = "my.custom.property";
        PropertyName propertyName = new PropertyName(expected);

        // Act: retrieve the name via the getter
        String actual = propertyName.getName();

        // Assert: the returned name matches the one supplied to the constructor
        assertEquals("The name returned by getName() should match the constructor argument", expected, actual);
        // Additionally verify using Hamcrest for expressive assertion
        assertThat("Hamcrest matcher should also confirm the name", actual, Matchers.is(expected));
    }
}
