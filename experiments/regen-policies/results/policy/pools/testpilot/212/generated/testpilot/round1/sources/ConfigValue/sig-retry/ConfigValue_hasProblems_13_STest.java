package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_hasProblems_13_STest {

    @Test
    public void testHasProblems() {
        // ConfigValue without any validation problems
        ConfigValue noProblem = ConfigValue.builder()
                .withName("my.prop.one")          // name
                .withValue("someValue")            // value
                .withSourceOrdinal(100)            // source ordinal
                .withSourceName("mySource")        // source name
                .withProblems(Collections.emptyList()) // problems
                .build();

        assertFalse("ConfigValue should report no problems when the problem list is empty",
                noProblem.hasProblems());

        // ConfigValue with a single validation problem
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("invalid value"); // only message constructor is available

        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(problem);

        ConfigValue withProblem = ConfigValue.builder()
                .withName("my.prop.two")
                .withValue("badValue")
                .withSourceOrdinal(200)
                .withSourceName("otherSource")
                .withProblems(problemList)
                .build();

        assertTrue("ConfigValue should report problems when the problem list is non‑empty",
                withProblem.hasProblems());
    }
}
