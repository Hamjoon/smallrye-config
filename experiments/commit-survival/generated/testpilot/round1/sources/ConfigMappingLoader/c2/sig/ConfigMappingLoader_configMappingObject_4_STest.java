package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;
import static org.junit.Assert.fail;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingLoader#configMappingObject(Class, ConfigMappingContext)}.
 */
public class ConfigMappingLoader_configMappingObject_4_STest {

    // A concrete class (not an interface) to trigger the validation logic in ConfigMappingLoader
    static class NotAnInterface {
        public String value() {
            return "should not be called";
        }
    }

    @Test
    public void testConfigMappingObject() {
        // Mock a ConfigMappingContext – the loader only needs a non‑null instance for this test
        ConfigMappingContext mockContext = Mockito.mock(ConfigMappingContext.class);

        try {
            // The method should reject a class that is not an interface
            ConfigMappingLoader.configMappingObject(NotAnInterface.class, mockContext);
            fail("Expected IllegalArgumentException because the supplied type is not an interface");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the requirement for an interface
            assertThat(e.getMessage(), containsString("interface"));
        }
    }
}
