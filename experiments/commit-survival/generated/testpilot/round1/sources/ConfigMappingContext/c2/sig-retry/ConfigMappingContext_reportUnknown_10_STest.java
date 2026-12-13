package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportUnknown_10_STest {

    @Test
    public void testReportUnknown() throws Exception {
        // --------------------------------------------------------------------
        // Mock the objects required by the public constructor of ConfigMappingContext
        // --------------------------------------------------------------------
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // the constructor expects two maps – they are not used by the method under test,
        // so we can safely pass empty immutable maps
        Map<String, List<Class<?>>> mapping = Collections.emptyMap();
        Map<String, Map<String, Set<String>>> groups = Collections.emptyMap();

        // --------------------------------------------------------------------
        // Create the context instance using the public constructor
        // --------------------------------------------------------------------
        ConfigMappingContext context = new ConfigMappingContext(config, mapping, groups);

        // --------------------------------------------------------------------
        // Prepare the internal list of unknown configuration paths.
        // The actual field name is not part of the public contract, therefore we locate
        // the first List‑typed field via reflection and inject our test data.
        // --------------------------------------------------------------------
        List<String> unknownPaths = new ArrayList<>();
        unknownPaths.add("my.prop");      // will be ignored
        unknownPaths.add("other.prop");   // should trigger a problem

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
            // Verify that the exception message mentions the non‑ignored unknown path.
            // We avoid using getProblems() because the method may not be present in
            // all versions of the library; checking the message is sufficient for the
            // purpose of this test.
            // ----------------------------------------------------------------
            String message = e.getMessage();
            assertNotNull("Exception message must not be null", message);
            assertTrue("Exception message should contain the unknown key 'other.prop'",
                    message.contains("other.prop"));
        }
    }
}
