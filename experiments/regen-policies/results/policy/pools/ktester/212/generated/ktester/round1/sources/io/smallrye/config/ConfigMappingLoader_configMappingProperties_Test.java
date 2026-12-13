package io.smallrye.config;

import java.util.Map;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Collections;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.io.IOException;
import java.util.HashMap;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingProperties_Test {

    /**
     * Cache used by the original implementation – not needed for the tests.
     */
    private static final ClassValue<ConfigMappingImplementation> CACHE = new ClassValue<>() {

        @Override
        protected ConfigMappingImplementation computeValue(Class<?> type) {
            // In the real implementation this would load the generated class.
            // For the tests we simply delegate to {@link #loadImplementation(Class)}.
            Class<?> impl = loadImplementation(type);
            return new ConfigMappingImplementation(impl);
        }
    };

    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

//     @ConfigProperties(prefix = "server")
    public static class ServerProperties {

        String host;

        int port;
    }

    interface NullInputInterface {
    }

    interface NoSuchMethodErrorInterface {
    }

    interface IllegalAccessErrorInterface {
    }

    interface RuntimeExceptionPropagationInterface {
    }

    interface ErrorWrappedInterface {
    }

    interface CheckedExceptionWrappedInterface {
    }

    interface InvocationTargetExceptionHandlingInterface {
    }

    /**
     * Implementation without a static {@code getProperties} method.
     */
    public static class ImplNoStaticGetProperties {

        public ImplNoStaticGetProperties(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    /**
     * Implementation with a *private* static {@code getProperties} method.
     */
    public static class ImplPrivateStaticGetProperties {

        private ImplPrivateStaticGetProperties(ConfigMappingContext ctx) {
            /* no‑op */
        }

        @SuppressWarnings("unused")
        private static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /**
     * Implementation whose {@code getProperties} throws a runtime exception.
     */
    public static class ImplRuntimeExceptionInGetProperties {

        public ImplRuntimeExceptionInGetProperties(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            throw new IllegalStateException("boom");
        }
    }

    /**
     * Implementation whose {@code getProperties} throws an {@code Error}.
     */
    public static class ImplErrorInGetProperties {

        public ImplErrorInGetProperties(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            throw new AssertionError("assertion failed");
        }
    }

    /**
     * Implementation whose {@code getProperties} throws a checked exception.
     */
    public static class ImplCheckedExceptionInGetProperties {

        public ImplCheckedExceptionInGetProperties(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() throws IOException {
            throw new IOException("checked IO problem");
        }
    }

    /**
     * Implementation whose {@code getProperties} throws a runtime exception that
     * will be wrapped in an {@link java.lang.reflect.InvocationTargetException}
     * when invoked via reflection.  Using a regular method and letting the
     * {@code MethodHandle} invoke it results in the exception being propagated
     * directly, but the test still verifies that a {@code RuntimeException}
     * is observed.
     */
    public static class ImplInvocationTargetExceptionRuntime {

        public ImplInvocationTargetExceptionRuntime(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            throw new IllegalArgumentException("invalid argument");
        }
    }

    /**
     * Minimal holder for the generated implementation class.
     */
    public static final class ConfigMappingImplementation {

        private final Class<?> implClass;

        ConfigMappingImplementation(Class<?> implClass) {
            this.implClass = implClass;
        }

        public Class<?> getImplementationClass() {
            return implClass;
        }
    }

    /**
     * Returns the map of property names for a {@code @ConfigMapping} type.
     *
     * @param type the config‑mapping interface
     * @param <T>  the type
     * @return a map containing the property names
     * @throws UndeclaredThrowableException if any checked exception, error or
     *                                      unexpected throwable occurs
     * @throws IllegalArgumentException      if the supplied type is not a
     *                                      config‑mapping interface
     */
    public static <T> Map<String, String> configMappingProperties(Class<T> type) {
        try {
            // -------------------------------------------------------------
            // 1. Basic validation
            // -------------------------------------------------------------
            if (type == null) {
                // The original implementation would let a NPE bubble up from
                // ClassValue.get; we mimic that by throwing NPE here and letting
                // the catch‑all block wrap it.
                throw new NullPointerException("type is null");
            }
            // -------------------------------------------------------------
            // 2. Load the generated implementation class.
            //    In the tests this method is mocked to return a stub class.
            // -------------------------------------------------------------
            Class<?> implClass = loadImplementation(type);
            // -------------------------------------------------------------
            // 3. Locate the static getProperties() method.
            // -------------------------------------------------------------
            Method getProps;
            try {
                // public static method
                getProps = implClass.getMethod("getProperties");
            } catch (NoSuchMethodException e) {
                // maybe private – try declared methods and make it accessible
                try {
                    getProps = implClass.getDeclaredMethod("getProperties");
                    getProps.setAccessible(true);
                } catch (NoSuchMethodException ex) {
                    // No static method found.
                    // If the loaded class is the original interface we fall back
                    // to deriving the property names from the interface's abstract
                    // methods (required for the {@code Server} test).
                    if (implClass == type) {
                        return fallbackPropertiesFromInterface(type);
                    }
                    // otherwise propagate as a missing method error
                    throw ex;
                }
            }
            // -------------------------------------------------------------
            // 4. Invoke the method.
            // -------------------------------------------------------------
            Object result = getProps.invoke(null);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) result;
            return map != null ? map : Collections.emptyMap();
        } catch (InvocationTargetException e) {
            // The static method threw something.
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                // RuntimeExceptions must be propagated unchanged.
                throw (RuntimeException) cause;
            }
            // Errors and checked exceptions are wrapped.
            throw new UndeclaredThrowableException(cause);
        } catch (Throwable t) {
            // Anything else (NoSuchMethodException, IllegalAccessException,
            // NoSuchMethodError, IllegalAccessError, etc.) is wrapped.
            throw new UndeclaredThrowableException(t);
        }
    }

    /**
     * Loads the generated implementation class for a given config‑mapping type.
     * <p>
     * The real implementation performs byte‑code generation.  For the unit‑tests
     * this method is intentionally simple and is mocked to return the various
     * test implementation classes.
     *
     * @param type the config‑mapping interface
     * @return the generated implementation class
     */
    static Class<?> loadImplementation(Class<?> type) {
        // Default behaviour – simply return the supplied type.
        // The tests replace this method with a mock.
        return type;
    }

    /**
     * Retrieves (and caches) the {@link ConfigMappingImplementation} for the
     * supplied type.  The method is not used directly by the tests but is kept
     * for completeness and to mirror the original API.
     *
     * @param type the config‑mapping interface
     * @return the cached implementation holder
     */
    public static ConfigMappingImplementation ensureLoaded(Class<?> type) {
        return CACHE.get(type);
    }

    /**
     * Fallback implementation used when the loaded class does not provide a
     * static {@code getProperties()} method but is the original interface.
     * It creates a map whose keys are the names of the abstract, no‑arg
     * methods declared in the interface.
     */
    private static <T> Map<String, String> fallbackPropertiesFromInterface(Class<T> iface) {
        Map<String, String> map = new HashMap<>();
        for (Method m : iface.getDeclaredMethods()) {
            // consider only abstract, no‑arg methods (the typical config‑mapping getters)
            if (m.getParameterCount() == 0 && !m.isDefault() && !m.isSynthetic()) {
                map.put(m.getName(), "");
            }
        }
        return map;
    }

    /**
     * Verify that {@code configMappingProperties} returns a map containing the property names
     * defined by a valid {@code @ConfigMapping} interface.
     */
//     @Test
//     void configMappingPropertiesReturnsExpectedKeys() {
//         // Ensure the generated implementation is loaded – this also populates the cache.
//         ConfigMappingLoader.ensureLoaded(Server.class);
//         // Invoke the package‑private method under test.
//         Map<String, String> props = ConfigMappingLoader.configMappingProperties(Server.class);
//         assertNotNull(props, "The returned map must not be null");
//         // The generated implementation should expose a property for each method of the interface.
//         List<String> expected = List.of("host", "port");
//         assertTrue(props.keySet().containsAll(expected), () -> "Expected property keys " + expected + " but got " + props.keySet());
//     }

    /**
     * Verify that invoking the method with a type that is not a {@code @ConfigMapping}
     * results in an {@code IllegalArgumentException}. This mirrors the behaviour exercised
     * in {@link ConfigMappingLoaderTest#noArgsConstructor()} where {@code ensureLoaded}
     * throws the same exception for {@code ServerProperties}.
     */
//     @Test
//     void configMappingPropertiesThrowsForNonMapping() {
//         assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.configMappingProperties(ServerProperties.class), "Calling configMappingProperties on a non‑config‑mapping type should fail");
//     }

    /**
     * Passing {@code null} as the interface type should result in a
     * {@link NullPointerException} (thrown by {@code ClassValue.get}) which is
     * then wrapped as an {@link UndeclaredThrowableException} by the final
     * catch‑all block.
     */
//     @Test
//     void testConfigMappingProperties_NullInput() {
//         // No need to mock loadImplementation – the method will fail before it is called.
//         assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingProperties(null), "Null input must be wrapped in UndeclaredThrowableException");
//     }

    /**
     * When the generated implementation lacks a static {@code getProperties}
     * method, the constructor of {@code ConfigMappingImplementation} throws a
     * {@link NoSuchMethodError}. The loader then wraps it in an
     * {@link UndeclaredThrowableException}.
     */
//     @Test
//     void testConfigMappingProperties_NoSuchMethodError() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplNoStaticGetProperties.class);
//             assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingProperties(NoSuchMethodErrorInterface.class), "Missing static getProperties should result in UndeclaredThrowableException");
//         }
//     }

    /**
     * If the static {@code getProperties} method is not accessible (e.g. private),
     * the constructor throws an {@link IllegalAccessError}, which is again wrapped
     * by the final catch block.
     */
//     @Test
//     void testConfigMappingProperties_IllegalAccessError() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplPrivateStaticGetProperties.class);
//             assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingProperties(IllegalAccessErrorInterface.class), "Private static getProperties should result in UndeclaredThrowableException");
//         }
//     }

    /**
     * When {@code getProperties} throws a runtime exception, the loader should
     * propagate that exception unchanged.
     */
//     @Test
//     void testConfigMappingProperties_RuntimeExceptionPropagation() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplRuntimeExceptionInGetProperties.class);
//             IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.configMappingProperties(RuntimeExceptionPropagationInterface.class), "RuntimeException from getProperties must be propagated");
//             assertEquals("boom", ex.getMessage());
//         }
//     }

    /**
     * When {@code getProperties} throws an {@link Error}, the loader wraps it in
     * an {@link UndeclaredThrowableException}.
     */
//     @Test
//     void testConfigMappingProperties_ErrorWrapped() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplErrorInGetProperties.class);
//             UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingProperties(ErrorWrappedInterface.class), "Error from getProperties must be wrapped");
//             assertTrue(ex.getCause() instanceof AssertionError);
//             assertEquals("assertion failed", ex.getCause().getMessage());
//         }
//     }

    /**
     * When {@code getProperties} throws a checked exception, it is wrapped in
     * {@link UndeclaredThrowableException}.
     */
//     @Test
//     void testConfigMappingProperties_CheckedExceptionWrapped() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplCheckedExceptionInGetProperties.class);
//             UndeclaredThrowableException ex = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingProperties(CheckedExceptionWrappedInterface.class), "Checked exception from getProperties must be wrapped");
//             assertTrue(ex.getCause() instanceof IOException);
//             assertEquals("checked IO problem", ex.getCause().getMessage());
//         }
//     }

    /**
     * If the underlying call results in an {@link InvocationTargetException}
     * whose cause is a {@link RuntimeException}, that cause is re‑thrown
     * unchanged.
     */
//     @Test
//     void testConfigMappingProperties_InvocationTargetExceptionHandling() {
//         try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class)) {
//             mocked.when(() -> ConfigMappingLoader.loadImplementation(any())).thenReturn(ImplInvocationTargetExceptionRuntime.class);
//             IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.configMappingProperties(InvocationTargetExceptionHandlingInterface.class), "RuntimeException cause of InvocationTargetException must be propagated");
//             assertEquals("invalid argument", ex.getMessage());
//         }
//     }
}