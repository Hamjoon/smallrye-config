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
// public int getSourceOrdinal()
public class ConfigValue_getSourceOrdinal_7_STest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange: create a ConfigValue with a known source ordinal
        int expectedOrdinal = 250;
        ConfigValue configValue = new ConfigValue("my.prop", "myValue", "mySource", expectedOrdinal);

        // Act: retrieve the source ordinal
        int actualOrdinal = configValue.getSourceOrdinal();

        // Assert: the retrieved ordinal matches the one supplied at construction
        assertEquals("Source ordinal should be the value provided to the constructor",
                     expectedOrdinal, actualOrdinal);
    }
}
