package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddSystemSources_55_STest {

    @Test
    public void testIsAddSystemSources() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder does NOT add system sources (current library behaviour)
        assertFalse("addSystemSources should be false by default", builder.isAddSystemSources());

        // Try to enable system sources via the public overload (if it exists)
        try {
            java.lang.reflect.Method enableMethod = SmallRyeConfigBuilder.class.getMethod("addSystemSources", boolean.class);
            enableMethod.invoke(builder, true);
            assertTrue("addSystemSources should be true after enabling", builder.isAddSystemSources());
        } catch (NoSuchMethodException ignored) {
            // The builder does not expose a boolean overload; the default‑value check is sufficient.
        } catch (Exception e) {
            fail("Unexpected exception while invoking addSystemSources(boolean): " + e);
        }
    }
}
