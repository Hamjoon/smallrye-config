package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#from()}.
 */
public class ConfigValue_from_27_SBUTest {

    @Test
    public void testFrom() {
        // create a problem instance – the current API only provides a single‑argument constructor
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem(
                "my.key");

        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);

        // build the original ConfigValue
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("myProfile")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(2)
                .withLineNumber(42)
                .withProblems(problems)
                .build();

        // use the from() method to obtain a new builder pre‑populated with the original values
        ConfigValue copy = original.from().build();

        // verify that all fields have been copied correctly
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getRawValue(), copy.getRawValue());
        assertEquals(original.getProfile(), copy.getProfile());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), copy.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getProblems(), copy.getProblems());

        // also verify that the list instance is the same (builder copies the reference)
        assertSame(problems, copy.getProblems());
    }
}
