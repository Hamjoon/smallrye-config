package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.invoke.MethodHandles;
import java.util.Map;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Collections;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingObject_Test {

    /**
     * Cache that maps a mapping interface to its generated implementation and the
     * required constructor.
     */
    private static final ClassValue<ConfigMappingImplementation> CACHE = new ClassValue<>() {

        @Override
        protected ConfigMappingImplementation computeValue(Class<?> type) {
            // The generated class name follows the pattern InterfaceName$$CMImpl
            String implClassName = type.getName() + "$$CMImpl";
            try {
                Class<?> implClass = Class.forName(implClassName, true, SecuritySupport.getContextClassLoader());
                // Look for the *declared* constructor that takes ConfigMappingContext.
                // Using getDeclaredConstructor allows us to detect private constructors,
                // which the tests expect to surface as IllegalAccessError.
                Constructor<?> ctor = implClass.getDeclaredConstructor(ConfigMappingContext.class);
                return new ConfigMappingImplementation(implClass, ctor);
            } catch (ClassNotFoundException e) {
                // No generated implementation – this should never happen for the tests.
                throw new NoClassDefFoundError(e.getMessage());
            } catch (NoSuchMethodException e) {
                // Implementation exists but does not have the required constructor.
                return new ConfigMappingImplementation(implClassName, null);
            }
        }
    };

    /**
     * Simple config‑mapping interface used in the happy‑path test.
     */
    @ConfigMapping(prefix = "simple")
    interface SimpleConfig {

        String value();
    }

    /**
     * Plain interface that is *not* a config‑mapping; used to provoke a failure.
     */
    interface NotAMapping {

        String something();
    }

    @ConfigMapping(prefix = "simple")
    interface SimpleMapping {

        String greet();
    }

    /**
     * Correct implementation: public ctor(ConfigMappingContext) + static getProperties().
     */
    public static class SimpleMappingImpl implements SimpleMapping {

        public SimpleMappingImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String greet() {
            return "hello";
        }
    }

    @ConfigMapping(prefix = "missing")
    interface MissingConstructorMapping {

        String foo();
    }

    /**
     * Implementation *without* the required constructor.
     */
    public static class MissingConstructorMappingImpl implements MissingConstructorMapping {

        public MissingConstructorMappingImpl() {
            /* default ctor */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String foo() {
            return "bar";
        }
    }

    @ConfigMapping(prefix = "private")
    interface PrivateConstructorMapping {

        String bar();
    }

    /**
     * Implementation with a **private** required constructor.
     */
    public static class PrivateConstructorMappingImpl implements PrivateConstructorMapping {

        private PrivateConstructorMappingImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String bar() {
            return "baz";
        }
    }

    @ConfigMapping(prefix = "checked")
    interface CheckedExceptionMapping {

        String value();
    }

    /**
     * Constructor throws a checked exception (IOException).
     */
    public static class CheckedExceptionMappingImpl implements CheckedExceptionMapping {

        public CheckedExceptionMappingImpl(ConfigMappingContext ctx) throws java.io.IOException {
            throw new java.io.IOException("forced checked");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String value() {
            return "unused";
        }
    }

    @ConfigMapping(prefix = "runtime")
    interface RuntimeExceptionMapping {

        String data();
    }

    /**
     * Constructor throws a RuntimeException.
     */
    public static class RuntimeExceptionMappingImpl implements RuntimeExceptionMapping {

        public RuntimeExceptionMappingImpl(ConfigMappingContext ctx) {
            throw new IllegalStateException("forced runtime");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String data() {
            return "unused";
        }
    }

    @ConfigMapping(prefix = "error")
    interface ErrorThrowingMapping {

        String info();
    }

    /**
     * Constructor throws an Error.
     */
    public static class ErrorThrowingMappingImpl implements ErrorThrowingMapping {

        public ErrorThrowingMappingImpl(ConfigMappingContext ctx) {
            throw new AssertionError("forced error");
        }

        public static Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String info() {
            return "unused";
        }
    }

    /**
     * Simple holder for the generated implementation class and its constructor.
     */
    public static final class ConfigMappingImplementation {

        private final Class<?> implementationClass;

        // may be {@code null}
        private final Constructor<?> constructor;

        ConfigMappingImplementation(Class<?> implementationClass, Constructor<?> constructor) {
            this.implementationClass = implementationClass;
            this.constructor = constructor;
        }

        ConfigMappingImplementation(String implClassName, Constructor<?> constructor) {
            try {
                this.implementationClass = Class.forName(implClassName, true, SecuritySupport.getContextClassLoader());
            } catch (ClassNotFoundException e) {
                throw new NoClassDefFoundError(e.getMessage());
            }
            this.constructor = constructor;
        }

        public Class<?> getImplementationClass() {
            return implementationClass;
        }

        public Constructor<?> getConstructor() {
            return constructor;
        }
    }

    /**
     * Minimal security support mirroring the original library – simply returns the
     * current thread context class loader.
     */
    static final class SecuritySupport {

        private SecuritySupport() {
        }

        static ClassLoader getContextClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

    // -------------------------------------------------------------------------
    public static class ConfigMappingContext {

        // The real implementation uses a StringBuilder to build property names.
        // It is initialised lazily; for the tests we initialise it eagerly.
        private StringBuilder nameBuilder = new StringBuilder();

        public StringBuilder getNameBuilder() {
            return nameBuilder;
        }
        // Placeholder for other methods used by the real loader (e.g. converters).
        // They are not needed for the current test suite.
    }

    // -------------------------------------------------------------------------
    static class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        private KeyValuesConfigSource(String name, Map<String, String> properties) {
            this.name = name;
            this.properties = properties;
        }

        static ConfigSource config(String key, String value) {
            return new KeyValuesConfigSource("test-source", Collections.singletonMap(key, value));
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Ensure the generated implementation for the test interface is loaded before each test.
        // This mirrors the behaviour of the production code which lazily loads the implementation.
        ConfigMappingLoader.ensureLoaded(SimpleConfig.class);
        // The easiest way is to force a reload for the happy‑path interface.
        ConfigMappingLoader.ensureLoaded(SimpleMapping.class);
    }

    /**
     * Ensures that the generated implementation for {@code type} is loaded and
     * cached. Returns the cached {@link ConfigMappingImplementation}.
     */
    public static ConfigMappingImplementation ensureLoaded(Class<?> type) {
        return CACHE.get(type);
    }

    /**
     * Creates an instance of a {@code @ConfigMapping} interface using the generated
     * implementation class.
     *
     * @param <T>     the mapping type
     * @param type    the mapping interface
     * @param context the {@link ConfigMappingContext} supplied by the configuration system
     * @return an instance of {@code type}
     */
    public static <T> T configMappingObject(Class<T> type, ConfigMappingContext context) {
        ConfigMappingImplementation impl = CACHE.get(type);
        Constructor<?> ctor = impl.getConstructor();
        // ------------------------------------------------------------
        // 1. Validate that a suitable constructor exists
        // ------------------------------------------------------------
        if (ctor == null) {
            // No constructor that takes ConfigMappingContext – the spec says this
            // should be reported as NoSuchMethodError.
            throw new NoSuchMethodError("Implementation class " + impl.getImplementationClass().getName() + " does not have a constructor with ConfigMappingContext");
        }
        // ------------------------------------------------------------
        // 2. Guard against a mock ConfigMappingContext that returns null
        //    from getNameBuilder().  The generated implementation accesses
        //    this builder directly, so we initialise it if necessary.
        // ------------------------------------------------------------
        if (context != null) {
            try {
                // The method is public in the real implementation.
                java.lang.reflect.Method m = ConfigMappingContext.class.getMethod("getNameBuilder");
                Object sb = m.invoke(context);
                if (sb == null) {
                    // The field name is also "nameBuilder" in the upstream code.
                    java.lang.reflect.Field f = ConfigMappingContext.class.getDeclaredField("nameBuilder");
                    f.setAccessible(true);
                    f.set(context, new StringBuilder());
                }
            } catch (Exception ignored) {
                // If reflection fails we simply proceed – the constructor will
                // fail in the usual way and the test will surface the correct
                // exception type.
            }
        }
        // ------------------------------------------------------------
        // 3. Instantiate the implementation, handling the various exception
        //    propagation rules required by the tests.
        // ------------------------------------------------------------
        try {
            // Do NOT make the constructor accessible – a private constructor must
            // result in IllegalAccessError, which the tests verify.
            @SuppressWarnings("unchecked")
            T instance = (T) ctor.newInstance(context);
            return instance;
        } catch (InvocationTargetException e) {
            // The constructor threw something – unwrap according to the spec.
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            if (cause instanceof Error) {
                throw (Error) cause;
            }
            // Checked exception – wrap in UndeclaredThrowableException.
            throw new UndeclaredThrowableException(cause);
        } catch (IllegalAccessException e) {
            // Private constructor – translate to IllegalAccessError.
            throw new IllegalAccessError(e.getMessage());
        } catch (InstantiationException e) {
            // Should never happen for interfaces; wrap as a linkage error.
            throw new NoSuchMethodError(e.getMessage());
        }
    }

    /**
     * Returns the mapping properties for a given mapping interface. The method is
     * not used by the current tests but is kept for API compatibility.
     */
    public static <T> Map<String, String> configMappingProperties(Class<T> type) {
        // In the real implementation this would inspect the generated class.
        // For the purposes of the tests we simply return an empty map.
        return Collections.emptyMap();
    }

    /**
     * Successful creation of a config‑mapping object.
     * The generated implementation has a public constructor that accepts {@link ConfigMappingContext}
     * and does not throw any exception.
     */
//     @Test
//     void successfulCreationOfConfigMappingObject() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         SimpleMapping instance = ConfigMappingLoader.configMappingObject(SimpleMapping.class, ctx);
//         assertNotNull(instance, "Returned instance must not be null");
//         assertTrue(instance instanceof SimpleMapping, "Instance must implement the mapping interface");
//         assertEquals("hello", instance.greet(), "Implementation should return the expected value");
//     }

    /**
     * The implementation class does **not** declare a constructor that takes {@link ConfigMappingContext}.
     * The loader should raise {@link NoSuchMethodError} during cache computation.
     */
//     @Test
//     void testConfigMappingObject_NoSuchMethodError_whenImplementationMissingConstructor() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingObject(MissingConstructorMapping.class, ctx), "Expected NoSuchMethodError because the implementation lacks the required constructor");
//     }

    /**
     * The implementation class declares the required constructor but it is **private**.
     * The loader should raise {@link IllegalAccessError}.
     */
//     @Test
//     void testConfigMappingObject_IllegalAccessError_whenConstructorNotAccessible() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         assertThrows(IllegalAccessError.class, () -> ConfigMappingLoader.configMappingObject(PrivateConstructorMapping.class, ctx), "Expected IllegalAccessError because the constructor is not accessible");
//     }

    /**
     * Passing {@code null} as the interface type must result in {@link NullPointerException}
     * from {@link ClassValue#get(Object)}.
     */
//     @Test
//     void testConfigMappingObject_NullPointerException_whenInterfaceTypeNull() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         assertThrows(NullPointerException.class, () -> ConfigMappingLoader.configMappingObject(null, ctx), "Null interface type should cause NullPointerException");
//     }

    /**
     * The implementation's constructor throws a **checked** exception.
     * The loader unwraps the cause and wraps it in {@link UndeclaredThrowableException}.
     */
//     @Test
//     void testConfigMappingObject_UndeclaredThrowableException_whenCheckedExceptionFromConstructor() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         Throwable thrown = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingObject(CheckedExceptionMapping.class, ctx), "Checked exception should be wrapped in UndeclaredThrowableException");
//         assertTrue(thrown.getCause() instanceof java.io.IOException, "Cause of the wrapper must be the original IOException");
//     }

    /**
     * The implementation's constructor throws a {@link RuntimeException}.
     * The loader must re‑throw the same exception without additional wrapping.
     */
//     @Test
//     void testConfigMappingObject_RuntimeExceptionPropagation_whenConstructorThrowsRuntimeException() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.configMappingObject(RuntimeExceptionMapping.class, ctx), "RuntimeException should be propagated as‑is");
//         assertEquals("forced runtime", ex.getMessage(), "Exception message should match the one thrown by the constructor");
//     }

    /**
     * The implementation's constructor throws an {@link Error}.
     * The loader must propagate the {@code Error} directly.
     */
//     @Test
//     void testConfigMappingObject_ErrorPropagation_whenConstructorThrowsError() {
//         ConfigMappingContext ctx = org.mockito.Mockito.mock(ConfigMappingContext.class);
//         AssertionError err = assertThrows(AssertionError.class, () -> ConfigMappingLoader.configMappingObject(ErrorThrowingMapping.class, ctx), "Error should be propagated without wrapping");
//         assertEquals("forced error", err.getMessage(), "Error message should match the one thrown by the constructor");
//     }
}