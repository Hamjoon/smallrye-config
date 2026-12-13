package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_withProblems_23_STest {

    @Test
    public void testWithProblems() {
        // original ConfigValue with no problems
        ConfigValue original = new ConfigValue(
                "my.prop",                     // name
                "myValue",                     // value
                "mySource",                    // source name
                100,                           // source ordinal
                false,                         // secret flag
                Collections.emptyList()       // problems
        );

        // create a list with a single problem
        Problem problem = new ConfigValidationException.Problem("my.prop", "must be set");
        List<Problem> newProblems = Collections.singletonList(problem);

        // invoke withProblems
        ConfigValue withProblems = original.withProblems(newProblems);

        // verify a new instance is returned
        assertNotSame("withProblems should return a new ConfigValue instance", original, withProblems);

        // verify that all original fields are preserved
        assertEquals("my.prop", withProblems.getName());
        assertEquals("myValue", withProblems.getValue());
        assertEquals("mySource", withProblems.getSourceName());
        assertEquals(100, withProblems.getSourceOrdinal());
        assertFalse(withProblems.isSecret());

        // verify that the problems list is the one supplied
        assertEquals("Problems list size should be 1", 1, withProblems.getProblems().size());
        assertSame("Problems list should be the exact list supplied", newProblems, withProblems.getProblems());
    }
}
