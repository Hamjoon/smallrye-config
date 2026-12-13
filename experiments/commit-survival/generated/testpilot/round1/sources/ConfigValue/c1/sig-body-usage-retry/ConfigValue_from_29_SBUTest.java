package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code ConfigValue#from()} method which should return a builder pre‑populated with the
 * values of the original {@code ConfigValue} instance.
 */
public class ConfigValue_from_29_SBUTest {

    @Test
    public void testFrom() {
        // ----- arrange -------------------------------------------------------
        // a dummy problem – we only need a non‑null instance for the list
        // ConfigValidationException.Problem only has a single‑String or RuntimeException constructor,
        // so we use the simple String constructor.
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(
                "dummy message");

        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);

        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(2)
                .withLineNumber(123)
                .withExtendedExpressionHandler(null) // no handler for this test
                .withProblems(problems)
                .build();

        // ----- act -----------------------------------------------------------
        ConfigValue copy = original.from().build();

        // ----- assert ---------------------------------------------------------
        assertEquals("name should be copied", original.getName(), copy.getName());
        assertEquals("value should be copied", original.getValue(), copy.getValue());
        assertEquals("rawValue should be copied", original.getRawValue(), copy.getRawValue());
        assertEquals("profile should be copied", original.getProfile(), copy.getProfile());
        assertEquals("configSourceName should be copied", original.getConfigSourceName(),
                copy.getConfigSourceName());
        assertEquals("configSourceOrdinal should be copied", original.getConfigSourceOrdinal(),
                copy.getConfigSourceOrdinal());
        assertEquals("configSourcePosition should be copied", original.getConfigSourcePosition(),
                copy.getConfigSourcePosition());
        assertEquals("lineNumber should be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("extendedExpressionHandler should be copied",
                original.getExtendedExpressionHandler(), copy.getExtendedExpressionHandler());
        assertEquals("problems list should be copied", original.getProblems(), copy.getProblems());
    }
}
