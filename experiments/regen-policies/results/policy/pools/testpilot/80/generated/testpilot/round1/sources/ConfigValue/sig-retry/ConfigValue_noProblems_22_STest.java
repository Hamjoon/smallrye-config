package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class ConfigValue_noProblems_22_STest {

    @Test
    public void testNoProblems() {
        // ----- case 1: no problems -----
        ConfigValue noProblemValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSourceOrdinal(100)
                .withSourceName("mySource")
                .withConfigSource(null)   // can be null for the test
                .withLocation(null)       // can be null for the test
                .build();

        // noProblems() must return the same instance and must not throw
        ConfigValue returned = noProblemValue.noProblems();
        assertSame(
                "noProblems() should return the same ConfigValue when there are no problems",
                noProblemValue,
                returned);

        // ----- case 2: with problems -----
        Problem problem = Problem.of("my.prop", "invalid value");
        List<Problem> problemList = new ArrayList<>();
        problemList.add(problem);

        ConfigValue withProblemValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("bad")
                .withSourceOrdinal(200)
                .withSourceName("badSource")
                .withConfigSource(null)
                .withLocation(null)
                .addProblem(problem)          // add the problem to the builder
                .build();

        try {
            withProblemValue.noProblems();
            fail("Expected ConfigValidationException to be thrown when problems are present");
        } catch (ConfigValidationException e) {
            // the exception should contain exactly the problem we supplied
            List<Problem> problems = e.getProblems();
            assertEquals("Exception should contain exactly one problem", 1, problems.size());
            assertEquals("Problem name should match", "my.prop", problems.get(0).getName());
            assertEquals("Problem reason should match", "invalid value", problems.get(0).getReason());
        }
    }
}
