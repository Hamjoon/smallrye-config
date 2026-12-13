package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#from()}.
 */
public class ConfigValue_from_29_SBUTest {

    @Test
    public void testFrom() {
        // Prepare a list of validation problems.
        // The {@link Problem} class only provides a constructor that accepts a single
        // message (or a RuntimeException).  The original test tried to use a two‑argument
        // constructor that does not exist, which caused the compilation error.
        // We therefore create the problem with the single‑argument constructor.
        List<Problem> problems = Collections.singletonList(
                new Problem("Invalid value for key: my.name"));

        // Build the original ConfigValue instance
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(3)
                .withLineNumber(42)
                .withExtendedExpressionHandler(null) // no handler for this test
                .withProblems(problems)
                .build();

        // Use the from() method to obtain a pre‑populated builder
        ConfigValueBuilder builder = original.from();

        // Build a new ConfigValue from that builder
        ConfigValue copy = builder.build();

        // Verify that all fields have been copied correctly
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getRawValue(), copy.getRawValue());
        assertEquals(original.getProfile(), copy.getProfile());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), copy.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), copy.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), copy.getProblems());

        // Ensure that the copy is a distinct object (not the same reference)
        assertNotSame(original, copy);
    }
}
