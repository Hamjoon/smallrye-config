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

public class ConfigValue_getSourceOrdinal_7_SBTest {

    @Test
    public void testGetSourceOrdinal() {
        // Build a ConfigValue with a known source ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.key")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(123)
                .build();

        // Verify that getSourceOrdinal returns the ordinal we set
        int sourceOrdinal = configValue.getSourceOrdinal();
        assertEquals(123, sourceOrdinal);
    }
}
