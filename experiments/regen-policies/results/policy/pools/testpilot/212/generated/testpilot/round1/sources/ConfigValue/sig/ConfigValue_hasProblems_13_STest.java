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
        ConfigValue noProblem = new ConfigValue(
                "my.prop.one",          // name
                "someValue",            // value
                100,                    // source ordinal
                "mySource",             // source name
                Collections.emptyList() // problems
        );
        assertFalse("ConfigValue should report no problems when the problem list is empty", noProblem.hasProblems());

        // ConfigValue with a single validation problem
        ConfigValidationException.Problem problem =
                new ConfigValidationException.Problem("my.prop.two", "invalid value");
        List<ConfigValidationException.Problem> problemList = new ArrayList<>();
        problemList.add(problem);

        ConfigValue withProblem = new ConfigValue(
                "my.prop.two",
                "badValue",
                200,
                "otherSource",
                problemList
        );
        assertTrue("ConfigValue should report problems when the problem list is non‑empty", withProblem.hasProblems());
    }
}
