package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConfigMappingContext#reportUnknown(java.util.List)}.
 */
public class ConfigMappingContext_reportUnknown_12_STest {

    @Test
    public void testReportUnknown() throws Exception {
        // -----------------------------------------------------------------
        // 1. Verify that an unknown configuration key that is *not* ignored
        //    causes a ConfigValidationException with a single problem that
        //    mentions the unknown key.
        // -----------------------------------------------------------------
        ConfigMappingInterface mappingMock = Mockito.mock(ConfigMappingInterface.class);
        SmallRyeConfig configMock = Mockito.mock(SmallRyeConfig.class);
        ConfigMappingContext ctx1 = new ConfigMappingContext(mappingMock, configMock);

        // add an unknown key via reflection (the method is package‑private)
        Method addUnknown = ConfigMappingContext.class.getDeclaredMethod("addUnknown", String.class);
        addUnknown.setAccessible(true);
        addUnknown.invoke(ctx1, "my.unknown.property");

        // No ignored paths – we expect an exception
        try {
            ctx1.reportUnknown(Collections.emptyList());
            fail("Expected ConfigValidationException because of an unknown property");
        } catch (ConfigValidationException e) {
            // exactly one problem should be reported
            assertEquals(1, e.getProblems().size());
            ConfigValidationException.Problem problem = e.getProblems().get(0);
            // the problem message must contain the unknown key
            assertThat(problem.getMessage(), Matchers.containsString("my.unknown.property"));
        }

        // -----------------------------------------------------------------
        // 2. Verify that the same unknown key is *ignored* when its prefix
        //    appears in the ignored‑paths list – no exception should be thrown.
        // -----------------------------------------------------------------
        ConfigMappingContext ctx2 = new ConfigMappingContext(mappingMock, configMock);
        addUnknown.invoke(ctx2, "my.ignored.property");

        // The ignored path list contains the prefix "my.ignored"
        List<String> ignored = Collections.singletonList("my.ignored");
        // Should complete without throwing
        ctx2.reportUnknown(ignored);
    }
}
