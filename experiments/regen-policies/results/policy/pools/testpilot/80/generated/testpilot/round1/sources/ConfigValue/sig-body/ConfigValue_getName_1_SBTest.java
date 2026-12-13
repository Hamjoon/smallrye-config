// Use this package and copy the imports your test needs.
package io.smallrye.config;
// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
// Use ConfigValidationException.Problem.
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

// io.smallrye.config.ConfigValue
// public String getName()
// @Override
//     public String getName() {
//         return name;
//     }
public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: build a ConfigValue with a known name
        String expectedName = "my.test.property";
        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("someValue")
                .withSourceName("testSource")
                .withSourceOrdinal(100)
                .build();

        // Act & Assert: verify that getName() returns the name supplied to the builder
        assertEquals("The ConfigValue name should match the one set via the builder",
                expectedName, configValue.getName());
    }
}
