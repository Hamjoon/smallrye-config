package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigMappingContext#reportUnknown(List)}.
 */
public class ConfigMappingContext_reportUnknown_10_STest {

    @Test
    public void testReportUnknown() {
        // Arrange – create a context and register a couple of unknown configuration paths
        ConfigMessages messages = Mockito.mock(ConfigMessages.class);
        ConfigMappingContext context = new ConfigMappingContext(
                ConfigMapping.NamingStrategy.KEBAB_CASE,
                messages);

        // two unknown paths, one of them will be ignored
        context.addUnknown("foo.bar");
        context.addUnknown("baz.qux");

        // only "foo.bar" is ignored
        List<String> ignored = Collections.singletonList("foo.bar");

        // Act & Assert – reportUnknown must throw a ConfigValidationException for the non‑ignored path
        try {
            context.reportUnknown(ignored);
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The exception should contain exactly one problem for the non‑ignored unknown path
            assertEquals("Exactly one problem should be reported", 1, e.getProblems().size());
            ConfigValidationException.Problem problem = e.getProblems().get(0);
            // The problem message should mention the unknown path "baz.qux"
            assertThat(problem.getMessage(), Matchers.containsString("baz.qux"));
        }
    }
}
