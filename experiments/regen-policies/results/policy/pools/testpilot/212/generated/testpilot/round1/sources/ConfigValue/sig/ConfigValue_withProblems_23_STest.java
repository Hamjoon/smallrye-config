package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_withProblems_23_STest {

    @Test
    public void testWithProblems() {
        // original ConfigValue with no problems
        ConfigValue original = new ConfigValue(
                "my.prop",                 // name
                "value",                   // value
                "raw",                     // rawValue
                100,                       // sourceOrdinal
                "my-source",               // sourceName
                false,                     // isExpression
                false,                     // isDefault
                Collections.emptyList()   // problems
        );

        // create a list of problems to attach
        List<Problem> problems = new ArrayList<>();
        problems.add(new Problem("first problem", "location1"));
        problems.add(new Problem("second problem", "location2"));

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
        assertEquals("Expression flag must stay unchanged", original.isExpression(), withProblems.isExpression());
        assertEquals("Default flag must stay unchanged", original.isDefault(), withProblems.isDefault());
    }
}
