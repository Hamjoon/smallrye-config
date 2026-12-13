package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_from_29_SBTest {

    @Test
    public void testFrom() {
        // Prepare data for the original ConfigValue
        String name = "my.name";
        String value = "myValue";
        String rawValue = "rawValue";
        String profile = "dev";
        String configSourceName = "mySource";
        int configSourceOrdinal = 100;
        int configSourcePosition = 5;
        int lineNumber = 10;
        // extendedExpressionHandler is optional – we use null for simplicity
        Object extendedExpressionHandler = null;
        List<ConfigValidationException.Problem> problems = Collections.emptyList();

        // Build the original ConfigValue
        ConfigValue.ConfigValueBuilder builder = new ConfigValue.ConfigValueBuilder()
                .withName(name)
                .withValue(value)
                .withRawValue(rawValue)
                .withProfile(profile)
                .withConfigSourceName(configSourceName)
                .withConfigSourceOrdinal(configSourceOrdinal)
                .withConfigSourcePosition(configSourcePosition)
                .withLineNumber(lineNumber)
                .withExtendedExpressionHandler(extendedExpressionHandler)
                .withProblems(problems);

        ConfigValue original = builder.build();

        // Use the from() method to obtain a new builder pre‑populated with the same data
        ConfigValue.ConfigValueBuilder copyBuilder = original.from();
        ConfigValue copy = copyBuilder.build();

        // Verify that every field has been copied correctly
        assertEquals(name, copy.getName());
        assertEquals(value, copy.getValue());
        assertEquals(rawValue, copy.getRawValue());
        assertEquals(profile, copy.getProfile());
        assertEquals(configSourceName, copy.getConfigSourceName());
        assertEquals(configSourceOrdinal, copy.getConfigSourceOrdinal());
        assertEquals(configSourcePosition, copy.getConfigSourcePosition());
        assertEquals(lineNumber, copy.getLineNumber());
        assertEquals(extendedExpressionHandler, copy.getExtendedExpressionHandler());
        assertEquals(problems, copy.getProblems());

        // Also ensure that the original and the copy are equal in terms of their content
        assertEquals(original, copy);
    }
}
