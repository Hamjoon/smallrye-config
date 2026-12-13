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
    public void testGetMappingsBuilder() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // First retrieval of the MappingBuilder
        Object mb1 = builder.getMappingsBuilder();
        assertNotNull("MappingsBuilder should not be null", mb1);

        // Subsequent retrieval should return the same instance
        Object mb2 = builder.getMappingsBuilder();
        assertSame("Subsequent calls must return the same MappingBuilder instance", mb1, mb2);

        // Verify that the returned object is the expected inner class
        String className = mb1.getClass().getName();
        assertTrue("MappingBuilder should be an inner class of SmallRyeConfigBuilder",
                className.contains("SmallRyeConfigBuilder$MappingBuilder"));

        // Use reflection to invoke addMapping(Class<?>) and ensure it is fluent
        try {
            java.lang.reflect.Method addMapping = mb1.getClass()
                    .getMethod("addMapping", Class.class);
            Object result = addMapping.invoke(mb1, DummyMapping.class);
            assertSame("addMapping should return the same MappingBuilder for chaining", mb1, result);
        } catch (Exception e) {
            fail("Invocation of addMapping failed: " + e);
        }
    }
}
