package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_10_STest {

    @Test
    public void testReportUnknown() throws Exception {
        // Mock a ConfigMapping – its behaviour is not needed for this test
        ConfigMapping mapping = Mockito.mock(ConfigMapping.class);

        // Create the context instance. The constructor that takes a ConfigMapping is the most
        // convenient one for unit‑testing; if the real class has a different public API the
        // test can be adapted accordingly.
        ConfigMappingContext context = new ConfigMappingContext(mapping);

        // --------------------------------------------------------------------
        // Prepare the internal list of unknown configuration paths.
        // The actual field name is not part of the public contract, therefore we locate
        // the first List‑typed field via reflection and inject our test data.
        // --------------------------------------------------------------------
        List<String> unknownPaths = new ArrayList<>();
        unknownPaths.add("my.prop");      // will be ignored
        unknownPaths.add("other.prop");  // should trigger a problem

        Field unknownField = null;
        for (Field f : ConfigMappingContext.class.getDeclaredFields()) {
            if (List.class.isAssignableFrom(f.getType())) {
                unknownField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal List field that stores unknown paths", unknownField);
        unknownField.setAccessible(true);
        unknownField.set(context, unknownPaths);

        // --------------------------------------------------------------------
        // Invoke the method under test with a list that contains only "my.prop"
        // --------------------------------------------------------------------
        try {
            context.reportUnknown(Arrays.asList("my.prop"));
            fail("Expected ConfigValidationException because 'other.prop' is unknown and not ignored");
        } catch (ConfigValidationException e) {
            // ----------------------------------------------------------------
            // Verify that the exception contains exactly one problem and that it
            // refers to the non‑ignored unknown path.
            // ----------------------------------------------------------------
            Set<Problem> problems = e.getProblems();
            assertEquals("Exactly one problem should be reported", 1, problems.size());

            Problem problem = problems.iterator().next();
            String message = problem.getMessage();
            assertNotNull("Problem message must not be null", message);
            assertThat("Problem message should contain the unknown key",
                    message, org.hamcrest.Matchers.containsString("other.prop"));
        }
    }
}
