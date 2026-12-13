package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ConfigMappingContext_reportProblem_7_SBTest {

    @Test
    public void testReportProblem() throws Exception {
        // Build a minimal SmallRyeConfig instance – the builder creates a usable config with default settings
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // The constructor of ConfigMappingContext requires three arguments:
        //   1) the SmallRyeConfig instance,
        //   2) a map of groups (empty for this test),
        //   3) a map of some internal metadata (also empty for this test).
        ConfigMappingContext context = new ConfigMappingContext(
                config,
                Collections.<String, List<Class<?>>>emptyMap(),
                Collections.<String, Map<String, Set<String>>>emptyMap()
        );

        // The exception we will report
        RuntimeException problem = new IllegalArgumentException("boom");

        // Invoke the method under test
        context.reportProblem(problem);

        // Access the private 'problems' field via reflection
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigValidationException.Problem> problems =
                (List<ConfigValidationException.Problem>) problemsField.get(context);

        // Verify that exactly one problem was recorded
        assertEquals("Exactly one problem should be recorded", 1, problems.size());

        // Verify that the recorded problem contains the exception message
        ConfigValidationException.Problem recorded = problems.get(0);
        assertThat(recorded.toString(), Matchers.containsString("boom"));
    }
}
