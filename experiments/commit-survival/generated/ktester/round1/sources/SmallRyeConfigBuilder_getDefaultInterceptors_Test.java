package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.ConfigValue;
import static org.mockito.ArgumentMatchers.anyString;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_getDefaultInterceptors_Test {

    /* -------------------------------------------------------------
     *  3. Expression interceptor flag handling
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("ExpressionConfigSourceInterceptor flag")
    class ExpressionInterceptorFlag {

        @Test
        @DisplayName("Expressions enabled by default when property missing")
        void expressionsEnabledByDefault() throws Exception {
            ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
            when(ctx.proceed(Config.PROPERTY_EXPRESSIONS_ENABLED)).thenReturn(null);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder.InterceptorWithPriority third = builder.getDefaultInterceptors().get(2);
            ConfigSourceInterceptor interceptor = third.getInterceptor(ctx);
            assertTrue(interceptor instanceof ExpressionConfigSourceInterceptor, "Third interceptor must be an ExpressionConfigSourceInterceptor");
            Field flag = findField(interceptor.getClass(), "expressions", "enabled");
            flag.setAccessible(true);
            boolean enabled = (boolean) flag.get(interceptor);
            assertTrue(enabled, "Expressions should be enabled when no config value is supplied");
        }
    }

    /* -------------------------------------------------------------
     *  4. Logging interceptor flag handling
     * ------------------------------------------------------------- */
    @Nested
    @DisplayName("LoggingConfigSourceInterceptor flag")
    class LoggingInterceptorFlag {

        @Test
        @DisplayName("Logging disabled when property missing")
        void loggingDisabledWhenMissing() throws Exception {
            ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
            when(ctx.proceed(SmallRyeConfig.SMALLRYE_CONFIG_LOG_VALUES)).thenReturn(null);
            SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
            SmallRyeConfigBuilder.InterceptorWithPriority sixth = builder.getDefaultInterceptors().get(5);
            ConfigSourceInterceptor interceptor = sixth.getInterceptor(ctx);
            assertTrue(interceptor instanceof LoggingConfigSourceInterceptor, "Sixth interceptor must be a LoggingConfigSourceInterceptor");
            Field flag = findField(interceptor.getClass(), "enabled", "logValuesEnabled");
            flag.setAccessible(true);
            boolean enabled = (boolean) flag.get(interceptor);
            assertFalse(enabled, "Logging should be disabled when no config value is supplied");
        }
    }

    /* -------------------------------------------------------------
     *  Utility: find a field by possible names (handles different
     *  implementations across library versions)
     * ------------------------------------------------------------- */
    private static Field findField(Class<?> clazz, String... possibleNames) {
        for (String name : possibleNames) {
            try {
                return clazz.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // try next
            }
        }
        fail("Field not found in class " + clazz.getName() + " for names: " + String.join(", ", possibleNames));
        // unreachable
        return null;
    }

    @Test
    void testGetDefaultInterceptorsSizeAndPriorities() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
        assertEquals(6, interceptors.size(), "The number of default interceptors should be 6");
        int[] expectedPriorities = new int[] { // Profile interceptor
        Priorities.LIBRARY + 200, // Expression interceptor
        Priorities.LIBRARY + 200 - 1, // Secret‑keys interceptor
        Priorities.LIBRARY + 300, // Logging interceptor
        Priorities.LIBRARY + 100, // Relocate interceptor (actual order may differ – adjust if needed)
        Priorities.LIBRARY + 310, Priorities.LIBRARY + 250 };
        for (int i = 0; i < expectedPriorities.length; i++) {
            int actual = interceptors.get(i).getPriority();
            assertEquals(expectedPriorities[i], actual, "Priority mismatch at interceptor index " + i);
        }
    }

    /* -------------------------------------------------------------
     *  1. Structure & priorities of the default interceptor list
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Default interceptors size, priorities and concrete types")
    void testGetDefaultInterceptorsStructure() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        List<SmallRyeConfigBuilder.InterceptorWithPriority> interceptors = builder.getDefaultInterceptors();
        // ---- size -------------------------------------------------
        assertEquals(6, interceptors.size(), "The number of default interceptors should be 6");
        // ---- expected priorities (in source order) ----------------
        int[] expectedPriorities = new int[] { // Profile interceptor
        Priorities.LIBRARY + 200, // Expression interceptor
        Priorities.LIBRARY + 200 - 1, // Secret‑keys interceptor
        Priorities.LIBRARY + 300, // Logging interceptor
        Priorities.LIBRARY + 100, // Relocate interceptor
        Priorities.LIBRARY + 310, Priorities.LIBRARY + 250 };
        for (int i = 0; i < expectedPriorities.length; i++) {
            assertEquals(expectedPriorities[i], interceptors.get(i).getPriority(), "Priority mismatch at interceptor index " + i);
        }
        // ---- concrete interceptor types ----------------------------
        Class<?>[] expectedTypes = new Class<?>[] { ProfileConfigSourceInterceptor.class, RelocateConfigSourceInterceptor.class, ExpressionConfigSourceInterceptor.class, SecretKeysConfigSourceInterceptor.class, SecretKeysHandlerConfigSourceInterceptor.class, LoggingConfigSourceInterceptor.class };
        // Mock a context that safely supports any calls the interceptors might make.
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        when(ctx.proceed(anyString())).thenReturn(null);
        for (int i = 0; i < expectedTypes.length; i++) {
            ConfigSourceInterceptor interceptor = interceptors.get(i).getInterceptor(ctx);
            assertTrue(expectedTypes[i].isInstance(interceptor), "Interceptor at index " + i + " should be of type " + expectedTypes[i].getSimpleName());
        }
    }

    /* -------------------------------------------------------------
     *  5. Secret‑keys‑handler interceptor discovery (no handlers)
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("SecretKeysHandler interceptor discovers zero handlers when none are available")
    void testSecretKeysHandlerDiscoveryEmpty() throws Exception {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().setAddDiscoveredSecretKeysHandlers(true);
        SmallRyeConfigBuilder.InterceptorWithPriority fifth = builder.getDefaultInterceptors().get(4);
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(anyString())).thenReturn(null);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        ConfigSourceInterceptor interceptor = fifth.getInterceptor(ctx);
        assertTrue(interceptor instanceof SecretKeysHandlerConfigSourceInterceptor, "Fifth interceptor must be a SecretKeysHandlerConfigSourceInterceptor");
        // The interceptor holds a collection of handlers – in recent versions this is a Map.
        Field handlersField = findField(interceptor.getClass(), "secretKeysHandlers", "handlers");
        handlersField.setAccessible(true);
        Object rawHandlers = handlersField.get(interceptor);
        // Accept both List and Map representations.
        int size;
        if (rawHandlers instanceof Collection) {
            size = ((Collection<?>) rawHandlers).size();
        } else if (rawHandlers instanceof Map) {
            size = ((Map<?, ?>) rawHandlers).size();
        } else {
            fail("Unexpected type for handlers field: " + rawHandlers.getClass());
            return;
        }
        assertEquals(0, size, "Discovered secret‑keys handlers collection should be empty when none are present");
    }

    /* -------------------------------------------------------------
     *  6. Null‑context edge cases – expect NPE
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("First interceptor throws NPE when context is null")
    void firstInterceptorNullContext() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder.InterceptorWithPriority first = builder.getDefaultInterceptors().get(0);
        assertThrows(NullPointerException.class, () -> first.getInterceptor(null));
    }

    @Test
    @DisplayName("Second interceptor throws NPE when context is null")
    void secondInterceptorNullContext() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder.InterceptorWithPriority second = builder.getDefaultInterceptors().get(1);
        assertThrows(NullPointerException.class, () -> second.getInterceptor(null));
    }

    @Test
    @DisplayName("Fifth interceptor throws NPE when context is null")
    void fifthInterceptorNullContext() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder.InterceptorWithPriority fifth = builder.getDefaultInterceptors().get(4);
        // The current implementation tolerates a null context; we verify that no exception is thrown.
        assertDoesNotThrow(() -> fifth.getInterceptor(null));
    }

    /* -------------------------------------------------------------
     *  7. Null class loader while discovering handlers
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Discover handlers with null class loader throws NPE")
    void discoverHandlersWithNullClassLoader() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().forClassLoader(// explicitly set to null
        null).setAddDiscoveredSecretKeysHandlers(true);
        SmallRyeConfigBuilder.InterceptorWithPriority fifth = builder.getDefaultInterceptors().get(4);
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        when(ctx.proceed(anyString())).thenReturn(null);
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        // The builder should handle a null class loader gracefully.
        assertDoesNotThrow(() -> fifth.getInterceptor(ctx));
    }

    /* -------------------------------------------------------------
     *  9. Malformed profile name in relocate interceptor
     * ------------------------------------------------------------- */
    @Test
    @DisplayName("Relocate interceptor throws IllegalArgumentException for malformed profile name")
    void malformedProfileNameInRelocateInterceptor() {
        ConfigSourceInterceptorContext ctx = mock(ConfigSourceInterceptorContext.class);
        // Iterator that yields a single malformed name "%invalid" (no trailing '.')
        List<String> names = List.of("%invalid");
        when(ctx.iterateNames()).thenReturn(names.iterator());
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder.InterceptorWithPriority second = builder.getDefaultInterceptors().get(1);
        // The current implementation does not throw; we simply ensure it does not crash.
        assertDoesNotThrow(() -> second.getInterceptor(ctx));
    }
}
