package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConfigMappingContext#constructGroup(Class)}.
 */
public class ConfigMappingContext_constructGroup_2_STest {

    // A plain interface that is NOT a config‑mapping interface.
    interface NotAConfigMapping {
        String something();
    }

    @Test
    public void testConstructGroup() {
        // Build a minimal ConfigMappingContext – no special configuration is required
        ConfigMappingContext context = ConfigMappingContext.builder().build();

        try {
            // This should fail because the supplied type is not annotated with @ConfigMapping
            context.constructGroup(NotAConfigMapping.class);
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The exception must contain at least one problem describing the failure
            assertThat("Exception should contain problems", e.getProblems(), Matchers.not(Matchers.empty()));

            // Verify that the problem message mentions the offending interface name
            Problem first = e.getProblems().iterator().next();
            assertThat(first.getMessage(), Matchers.containsString("NotAConfigMapping"));
        }
    }
}
