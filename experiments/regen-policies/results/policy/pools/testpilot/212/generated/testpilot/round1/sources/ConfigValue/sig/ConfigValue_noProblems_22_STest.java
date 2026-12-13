package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Collections;

/**
 * Tests for {@link ConfigValue#noProblems()}.
 */
public class ConfigValue_noProblems_22_STest {

    @Test
    public void testNoProblems() {
        // -----------------------------------------------------------------
        // 1. ConfigValue without any validation problems – should return itself
        // -----------------------------------------------------------------
        ConfigValue cvNoProblems = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        ConfigValue returned = cvNoProblems.noProblems();
        assertSame("When there are no problems the same ConfigValue instance must be returned",
                cvNoProblems, returned);

        // -----------------------------------------------------------------
        // 2. ConfigValue with a validation problem – should throw ConfigValidationException
        // -----------------------------------------------------------------
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop", "invalid value");

        ConfigValue cvWithProblem = ConfigValue.builder()
                .withName("my.prop")
                .withValue("badValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProblems(Collections.singletonList(problem))
                .build();

        try {
            cvWithProblem.noProblems();
            fail("Expected ConfigValidationException because the ConfigValue contains problems");
        } catch (ConfigValidationException e) {
            // Verify that the exception carries the correct information
            assertEquals("my.prop", e.getName());
            assertEquals("badValue", e.getValue());
            assertThat("Exception must contain the exact problem that was supplied",
                    e.getProblems(), Matchers.contains(problem));
        }
    }
}
