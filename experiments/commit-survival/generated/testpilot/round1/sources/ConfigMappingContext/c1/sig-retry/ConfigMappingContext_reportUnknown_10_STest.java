package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link ConfigMappingContext#reportUnknown(List)}.
 */
public class ConfigMappingContext_reportUnknown_10_STest {

    @Test
    public void testReportUnknown() throws Exception {
        // Arrange – create a context with a mocked SmallRyeConfig and empty internal maps
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigMappingContext context = new ConfigMappingContext(
                config,
                Collections.emptyMap(),
                Collections.emptyMap());

        // Use reflection to populate the internal set of unknown configuration paths
        Field unknownsField = ConfigMappingContext.class.getDeclaredField("unknowns");
        unknownsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<String> unknowns = (Set<String>) unknownsField.get(context);
        unknowns.add("foo.bar");
        unknowns.add("baz.qux");

        // only "foo.bar" is ignored
        List<String> ignored = Collections.singletonList("foo.bar");

        // Act & Assert – reportUnknown must throw a ConfigValidationException for the non‑ignored path
        try {
            context.reportUnknown(ignored);
            fail("Expected ConfigValidationException to be thrown");
        } catch (ConfigValidationException e) {
            // The exception message should mention the unknown path "baz.qux"
            assertThat(e.getMessage(), Matchers.containsString("baz.qux"));
            // and should not mention the ignored path
            assertThat(e.getMessage(), not(Matchers.containsString("foo.bar")));
        }
    }

    // Helper matcher for the negative check
    private static org.hamcrest.Matcher<String> not(org.hamcrest.Matcher<String> matcher) {
        return org.hamcrest.core.IsNot.not(matcher);
    }
}
