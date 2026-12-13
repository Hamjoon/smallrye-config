package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@code ConfigValue#from()} method – it must copy every attribute of the source
 * {@code ConfigValue} into a new {@code ConfigValueBuilder} so that the built instance is
 * equal (field‑by‑field) to the original.
 */
public class ConfigValue_from_27_SBTest {

    @Test
    public void testFrom() {
        // ----------------------------------------------------------------------
        // 1. Build an original ConfigValue with all fields populated
        // ----------------------------------------------------------------------
        List<ConfigValidationException.Problem> problems = Collections.singletonList(
                // In the current SmallRye Config version the Problem class only has a
                // single‑argument constructor (the message).  The key is not exposed,
                // so we only set the message.
                new ConfigValidationException.Problem("invalid value")
        );

        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withProfile("dev")
                .withConfigSourceName("my-source")
                .withConfigSourceOrdinal(250)
                .withConfigSourcePosition(5)
                .withLineNumber(42)
                .withProblems(problems)
                .build();

        // ----------------------------------------------------------------------
        // 2. Use the from() method to obtain a builder pre‑populated with the original data
        // ----------------------------------------------------------------------
        ConfigValue.ConfigValueBuilder builder = original.from();

        // ----------------------------------------------------------------------
        // 3. Build a new ConfigValue from that builder
        // ----------------------------------------------------------------------
        ConfigValue copy = builder.build();

        // ----------------------------------------------------------------------
        // 4. Verify that every attribute of the copy matches the original
        // ----------------------------------------------------------------------
        assertEquals("name must be copied", original.getName(), copy.getName());
        assertEquals("value must be copied", original.getValue(), copy.getValue());
        assertEquals("rawValue must be copied", original.getRawValue(), copy.getRawValue());
        assertEquals("profile must be copied", original.getProfile(), copy.getProfile());
        assertEquals("configSourceName must be copied", original.getConfigSourceName(),
                copy.getConfigSourceName());
        assertEquals("configSourceOrdinal must be copied", original.getConfigSourceOrdinal(),
                copy.getConfigSourceOrdinal());
        assertEquals("configSourcePosition must be copied", original.getConfigSourcePosition(),
                copy.getConfigSourcePosition());
        assertEquals("lineNumber must be copied", original.getLineNumber(), copy.getLineNumber());

        // Problems list – we expect the same content (order and size) but not necessarily the same instance
        assertNotNull("problems list must not be null", copy.getProblems());
        assertEquals("problems size must be copied", problems.size(), copy.getProblems().size());
        assertEquals("problem message must be copied",
                problems.get(0).getMessage(), copy.getProblems().get(0).getMessage());
    }
}
