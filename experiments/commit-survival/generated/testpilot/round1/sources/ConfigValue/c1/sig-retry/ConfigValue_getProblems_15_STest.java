package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

public class ConfigValue_getProblems_15_STest {

    @Test
    public void testGetProblems() {
        // Prepare a problem instance using the available single‑argument constructor
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("my.key: Invalid value");

        // Put the problem into a list
        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(problem);

        // Build a ConfigValue that contains the problem list
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.key")
                .withValue("someValue")
                .withConfigSourceName("testSource")   // correct builder method name
                .withConfigSourceOrdinal(100)
                .withProblems(problemList)
                .build();

        // Retrieve the problems from the ConfigValue
        List<ConfigValidationException.Problem> retrievedProblems = configValue.getProblems();

        // Verify that the list contains exactly the problem we supplied
        assertEquals("There should be exactly one problem", 1, retrievedProblems.size());
        assertSame("The problem instance should be the same as the one supplied", problem, retrievedProblems.get(0));
    }
}
