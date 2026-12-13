package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;
import java.util.List;

public class ConfigValue_from_27_SBUTest {

    @Test
    public void testFrom() {
        // Create a problem instance to be used in the ConfigValue.
        // The Problem class only provides a single‑String constructor (key) or a RuntimeException constructor.
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("test.key");
        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);

        // Build the original ConfigValue with all fields populated.
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withProfile("myProfile")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .withConfigSourcePosition(5)
                .withLineNumber(10)
                .withProblems(problems)
                .build();

        // Use the from() method to obtain a pre‑populated builder and build a copy.
        ConfigValue copy = original.from().build();

        // Verify that every property has been copied correctly.
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getRawValue(), copy.getRawValue());
        assertEquals(original.getProfile(), copy.getProfile());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), copy.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), copy.getLineNumber());

        // Verify that the problems list is correctly transferred.
        assertThat(copy.getProblems(), Matchers.containsInAnyOrder(problem));
    }
}
