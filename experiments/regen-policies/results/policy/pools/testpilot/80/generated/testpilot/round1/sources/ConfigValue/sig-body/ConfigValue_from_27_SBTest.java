package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_from_27_SBTest {

    @Test
    public void testFrom() {
        // Prepare a problem instance
        Problem problem = new ConfigValidationException.Problem("my.name", "invalid value");

        // Build the original ConfigValue with all fields populated
        ConfigValue original = ConfigValue.builder()
                .withName("my.name")
                .withValue("myValue")
                .withRawValue("rawValue")
                .withProfile("dev")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(2)
                .withLineNumber(10)
                .withProblems(Collections.singletonList(problem))
                .build();

        // Use the from() method to obtain a builder pre‑populated with the original values
        ConfigValue.ConfigValueBuilder builder = original.from();

        // Build a new ConfigValue from that builder
        ConfigValue copy = builder.build();

        // Verify that every property has been copied correctly
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getRawValue(), copy.getRawValue());
        assertEquals(original.getProfile(), copy.getProfile());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), copy.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), copy.getLineNumber());

        List<Problem> originalProblems = original.getProblems();
        List<Problem> copyProblems = copy.getProblems();
        assertNotNull(originalProblems);
        assertNotNull(copyProblems);
        assertEquals(originalProblems.size(), copyProblems.size());
        assertEquals(originalProblems.get(0).getKey(), copyProblems.get(0).getKey());
        assertEquals(originalProblems.get(0).getMessage(), copyProblems.get(0).getMessage());
    }
}
