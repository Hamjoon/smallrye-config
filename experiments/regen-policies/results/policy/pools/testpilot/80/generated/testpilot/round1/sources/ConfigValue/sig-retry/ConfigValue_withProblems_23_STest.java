package io.smallrye.config;

import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigValue_withProblems_23_STest {

    @Test
    public void testWithProblems() {
        // original ConfigValue with no problems – built via the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withSecret(false)
                .withProblems(Collections.emptyList())
                .build();

        // create a list with a single problem using the factory method provided by ConfigValidationException
        Problem problem = ConfigValidationException.problem("my.prop", "must be set");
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
