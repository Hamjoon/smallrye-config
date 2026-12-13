package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigValue#withProblems(java.util.List)}.
 */
public class ConfigValue_withProblems_25_STest {

    @Test
    public void testWithProblems() {
        // original ConfigValue without any problems
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                // source name is optional – we omit it to stay compatible with the builder API
                .withSourceOrdinal(100)
                // secret flag is optional – we omit it if the builder does not support it
                .build();

        // a new list of problems to attach – the Problem class in this version only
        // accepts a single message argument
        List<Problem> newProblems = Collections.singletonList(
                new Problem("my.prop: invalid value")
        );

        // invoke the method under test
        ConfigValue withProblems = original.withProblems(newProblems);

        // the returned instance must be a different object
        assertNotSame("withProblems should return a new ConfigValue instance", original, withProblems);

        // all original attributes must be preserved
        assertEquals(original.getName(), withProblems.getName());
        assertEquals(original.getValue(), withProblems.getValue());
        assertEquals(original.getSourceName(), withProblems.getSourceName());
        assertEquals(original.getSourceOrdinal(), withProblems.getSourceOrdinal());

        // the secret flag (if present) must be preserved – use the getter that exists
        // ConfigValue defines getSecret() in this version
        assertEquals(original.getSecret(), withProblems.getSecret());

        // the problems list must be exactly the one supplied
        assertThat(withProblems.getProblems(), Matchers.containsInAnyOrder(newProblems.toArray()));
    }
}
