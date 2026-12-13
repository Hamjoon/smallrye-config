package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_50_STest {

    @ConfigMapping(prefix = "dummy")
    public interface DummyMapping {
        String foo();
    }

    @Test
    public void testGetMappingsBuilder() throws Exception {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First retrieval of the MappingsBuilder
        Object mb1 = builder.getMappingsBuilder();
        assertNotNull("MappingsBuilder should not be null", mb1);

        // Subsequent retrieval should return the same instance
        Object mb2 = builder.getMappingsBuilder();
        assertSame("Subsequent calls must return the same MappingsBuilder instance", mb1, mb2);

        // Verify that the returned object is the expected inner class (name may be MappingBuilder or MappingsBuilder)
        String className = mb1.getClass().getName();
        assertTrue("MappingsBuilder should be an inner class of SmallRyeConfigBuilder",
                className.contains("SmallRyeConfigBuilder$MappingBuilder") ||
                className.contains("SmallRyeConfigBuilder$MappingsBuilder"));

        // Use reflection to invoke addMapping(Class<?>) and ensure it is fluent.
        // The exact signature may vary (e.g., generic bounds), so we locate the method dynamically.
        java.lang.reflect.Method addMappingMethod = null;
        for (java.lang.reflect.Method m : mb1.getClass().getMethods()) {
            if ("addMapping".equals(m.getName())
                    && m.getParameterCount() == 1
                    && Class.class.isAssignableFrom(m.getParameterTypes()[0])) {
                addMappingMethod = m;
                break;
            }
        }
        assertNotNull("addMapping method should exist on the MappingsBuilder", addMappingMethod);

        // Make it accessible in case it's package‑private
        addMappingMethod.setAccessible(true);
        Object result = addMappingMethod.invoke(mb1, DummyMapping.class);
        assertSame("addMapping should return the same MappingsBuilder for chaining", mb1, result);
    }
}
