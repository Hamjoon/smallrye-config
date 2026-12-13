package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_withProblems_23_STest {

    @Test
    public void testWithProblems() {
        // original ConfigValue with no problems – built via the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("value")                // value
                .withRawValue("raw")               // rawValue
                .withSourceOrdinal(100)            // sourceOrdinal
                .withSourceName("my-source")       // sourceName
                .withExpression(false)             // isExpression
                .withDefault(false)                // isDefault
                .withProblems(Collections.emptyList()) // problems
                .build();

        // create a list of problems to attach
        List<Problem> problems = new ArrayList<>();
        // the Problem class in this version only accepts a single‑argument constructor (message)
        problems.add(new Problem("first problem"));
        problems.add(new Problem("second problem"));

        // invoke the method under test
        ConfigValue withProblems = original.withProblems(problems);

        // the returned instance must contain the supplied problems
        assertEquals("Problems list should be the one supplied", problems, withProblems.getProblems());

        // all other properties must stay unchanged
        assertEquals("Name must stay unchanged", original.getName(), withProblems.getName());
        assertEquals("Value must stay unchanged", original.getValue(), withProblems.getValue());
        assertEquals("Raw value must stay unchanged", original.getRawValue(), withProblems.getRawValue());
        assertEquals("Source ordinal must stay unchanged", original.getSourceOrdinal(), withProblems.getSourceOrdinal());
        assertEquals("Source name must stay unchanged", original.getSourceName(), withProblems.getSourceName());
        // the version of ConfigValue used in this project does not expose isExpression() / isDefault()
        // therefore we only verify the fields that are available.
    }
}
