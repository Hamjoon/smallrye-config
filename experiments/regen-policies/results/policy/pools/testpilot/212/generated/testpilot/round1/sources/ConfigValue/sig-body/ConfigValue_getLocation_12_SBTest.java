package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConfigValue_getLocation_12_SBTest {

    @Test
    public void testGetLocation() {
        // ConfigValue with a valid line number should include the line number in the location
        ConfigValue withLine = ConfigValue.builder()
                .withName("example.name")
                .withValue("exampleValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)
                .build();

        assertEquals("mySource:42", withLine.getLocation());

        // ConfigValue with lineNumber == -1 should return only the source name
        ConfigValue withoutLine = ConfigValue.builder()
                .withName("another.name")
                .withValue("anotherValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(-1)
                .build();

        assertEquals("mySource", withoutLine.getLocation());
    }
}
