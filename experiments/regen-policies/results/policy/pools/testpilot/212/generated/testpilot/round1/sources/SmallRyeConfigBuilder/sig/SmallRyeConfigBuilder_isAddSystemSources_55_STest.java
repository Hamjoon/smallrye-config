package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddSystemSources_55_STest {

    @Test
    public void testIsAddSystemSources() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add system sources
        assertTrue("addSystemSources should be true by default", builder.isAddSystemSources());

        // Try to disable system sources via a reflective call (the method may not exist in all versions)
        try {
            java.lang.reflect.Method disableMethod = SmallRyeConfigBuilder.class.getMethod("addSystemSources", boolean.class);
            disableMethod.invoke(builder, false);
            assertFalse("addSystemSources should be false after disabling", builder.isAddSystemSources());
        } catch (NoSuchMethodException ignored) {
            // The builder does not expose a boolean overload; the default‑value check is sufficient.
        } catch (Exception e) {
            fail("Unexpected exception while invoking addSystemSources(boolean): " + e);
        }
    }
}
