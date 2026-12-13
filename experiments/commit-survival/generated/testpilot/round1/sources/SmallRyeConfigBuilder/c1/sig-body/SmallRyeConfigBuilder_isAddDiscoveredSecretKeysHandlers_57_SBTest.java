package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_57_SBTest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Capture the initial state (the default may be true or false – we don't assume)
        boolean initial = builder.isAddDiscoveredSecretKeysHandlers();

        // Invoke the method that is supposed to enable the handling of discovered secret keys
        // The method returns the builder itself, allowing fluent usage.
        SmallRyeConfigBuilder returned = builder.addDiscoveredSecretKeysHandlers();

        // Verify that the fluent API returns the same instance
        assertSame("addDiscoveredSecretKeysHandlers() should return the same builder instance", builder, returned);

        // After the call the flag must be true, regardless of its initial value
        assertTrue("After calling addDiscoveredSecretKeysHandlers(), the flag must be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // For completeness, ensure that the flag can be toggled off via the overloaded method
        // (if present). We use reflection to avoid compilation errors on older versions.
        try {
            java.lang.reflect.Method setter = SmallRyeConfigBuilder.class
                    .getMethod("addDiscoveredSecretKeysHandlers", boolean.class);
            setter.invoke(builder, false);
            assertFalse("After disabling, the flag must be false", builder.isAddDiscoveredSecretKeysHandlers());
        } catch (NoSuchMethodException ignored) {
            // The overload does not exist in this version – the test is still valid.
        } catch (Exception e) {
            fail("Unexpected exception while toggling the flag via reflection: " + e);
        }
    }
}
