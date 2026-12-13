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
// public String getValue()
// @Override
//     public String getValue() {
//         return value;
//     }
public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Normal value
        ConfigValue cv = ConfigValue.builder()
                .withName("test.key")
                .withValue("expected")
                .withRawValue("raw")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("expected", cv.getValue());

        // Null value
        ConfigValue cvNull = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)
                .withRawValue(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(200)
                .build();

        assertNull(cvNull.getValue());
    }
}
