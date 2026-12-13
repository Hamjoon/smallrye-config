package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link ConfigValue#getProblems()}.
 */
public class ConfigValue_getProblems_14_STest {

    @Test
    public void testGetProblems() {
        // arrange – create a problem list and a ConfigValue that contains it
        List<Problem> problems = new ArrayList<>();
        problems.add(new ConfigValidationException.Problem("invalid value", "my.prop"));

        ConfigValue configValue = new ConfigValue(
                "my.prop",                 // name
                "someValue",               // value
                "mySource",                // source name
                100,                       // source ordinal
                false,                     // isExpression
                false,                     // isSecret
                problems);                 // problems

        // act – retrieve the problems from the ConfigValue
        List<Problem> returnedProblems = configValue.getProblems();

        // assert – the returned list contains exactly the problem we supplied
        assertThat(returnedProblems, Matchers.contains(problems.get(0)));
        // also verify that the list is the same instance (ConfigValue returns the list it was given)
        assertSame(problems, returnedProblems);
    }
}
