package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.invocation.Invocation;
import org.mockito.mock.MockingDetails;

import java.lang.reflect.Field;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SmallRyeConfigBuilder#withMappingDefaults(boolean)}.
 *
 * The method delegates to {@code mappingsBuilder.registerDefaults(...)}.
 * We replace the internal {@code mappingsBuilder} with a Mockito mock and verify
 * that the correct argument (the builder itself when {@code true},
 * {@code null} when {@code false}) is passed.
 */
public class SmallRyeConfigBuilder_withMappingDefaults_35_SBTest {

    @Test
    public void testWithMappingDefaults() throws Exception {
        // Create a builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Obtain the private inner class SmallRyeConfigBuilder$MappingsBuilder
        Class<?> mappingsBuilderClass = Class.forName(
                "io.smallrye.config.SmallRyeConfigBuilder$MappingsBuilder");

        // Create a Mockito mock for that inner class
        Object mockMappingsBuilder = Mockito.mock(mappingsBuilderClass);

        // Replace the private field 'mappingsBuilder' with our mock
        Field field = SmallRyeConfigBuilder.class.getDeclaredField("mappingsBuilder");
        field.setAccessible(true);
        field.set(builder, mockMappingsBuilder);

        // -----------------------------------------------------------------
        // 1. mappingDefaults = true  →  registerDefaults(this) should be called
        // -----------------------------------------------------------------
        builder.withMappingDefaults(true);
        assertInvocation(mockMappingsBuilder, builder);

        // Reset the mock to verify the next call independently
        Mockito.reset(mockMappingsBuilder);

        // -----------------------------------------------------------------
        // 2. mappingDefaults = false →  registerDefaults(null) should be called
        // -----------------------------------------------------------------
        builder.withMappingDefaults(false);
        assertInvocation(mockMappingsBuilder, null);
    }

    /**
     * Asserts that {@code registerDefaults} was invoked exactly once on the given mock
     * with the expected argument.
     *
     * @param mock          the mock of {@code SmallRyeConfigBuilder$MappingsBuilder}
     * @param expectedArg   the expected argument passed to {@code registerDefaults}
     */
    private static void assertInvocation(Object mock, Object expectedArg) {
        MockingDetails details = Mockito.mockingDetails(mock);
        List<Invocation> invocations = details.getInvocations();

        // Find the invocation of the method named "registerDefaults"
        Invocation targetInvocation = null;
        for (Invocation inv : invocations) {
            if ("registerDefaults".equals(inv.getMethod().getName())) {
                targetInvocation = inv;
                break;
            }
        }

        assertNotNull("registerDefaults should have been invoked", targetInvocation);
        assertEquals("registerDefaults should be invoked exactly once",
                1, invocations.stream()
                        .filter(i -> "registerDefaults".equals(i.getMethod().getName()))
                        .count());

        // Verify the argument (may be null)
        Object actualArg = targetInvocation.getArgument(0);
        assertSame("registerDefaults argument mismatch", expectedArg, actualArg);
    }
}
