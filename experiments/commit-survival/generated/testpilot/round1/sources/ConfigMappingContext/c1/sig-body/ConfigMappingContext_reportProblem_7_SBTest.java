package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.List;

public class ConfigMappingContext_reportProblem_7_SBTest {

    @Test
    public void testReportProblem() throws Exception {
        // Create a fresh context (the default constructor is public in the library)
        ConfigMappingContext context = new ConfigMappingContext();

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
