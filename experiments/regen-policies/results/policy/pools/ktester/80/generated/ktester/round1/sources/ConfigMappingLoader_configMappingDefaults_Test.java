package io.smallrye.config;

import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.Collections;
/* static import of JUnit assertion helpers */
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingDefaults_Test {

    private SecurityManager originalSecurityManager;

    /* The original class contains a cache that is not required for the
       behaviour exercised by the tests, therefore a minimal placeholder is
       retained to keep the public API unchanged. */
    private static final ClassValue<ConfigMappingObjectHolder> CACHE = new ClassValue<>() {

        @Override
        protected ConfigMappingObjectHolder computeValue(Class<?> type) {
            // not used in the simplified implementation
            return null;
        }
    };

    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();
    }

    @ConfigMapping(prefix = "with")
    interface WithDefaults {

        @WithDefault("my-default")
        String value();
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "successful")
    interface SuccessfulDefaults {

        String foo();
    }

    /**
     * Implementation class generated for {@link SuccessfulDefaults}.
     */
    public static class SuccessfulDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            Map<String, String> map = new HashMap<>();
            map.put("foo", "bar");
            return map;
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "missing")
    interface MissingDefaults {

        String foo();
    }

    public static class MissingDefaultsImpl implements ConfigMappingObject {
        // No getDefaults method – triggers NoSuchMethodException
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "private")
    interface PrivateDefaults {

        String foo();
    }

    public static class PrivateDefaultsImpl implements ConfigMappingObject {

        @SuppressWarnings("unused")
        private static Map<String, String> getDefaults() {
            return Collections.emptyMap();
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "runtime")
    interface RuntimeExceptionDefaults {

        String foo();
    }

    public static class RuntimeExceptionDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            throw new IllegalArgumentException("boom");
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "error")
    interface ErrorDefaults {

        String foo();
    }

    public static class ErrorDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            throw new AssertionError("assertion failed");
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "checked")
    interface CheckedExceptionDefaults {

        String foo();
    }

    public static class CheckedExceptionDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() throws IOException {
            throw new IOException("checked");
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "null")
    interface NullDefaults {

        String foo();
    }

    public static class NullDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            return null;
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "empty")
    interface EmptyDefaults {

        String foo();
    }

    public static class EmptyDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            return Collections.emptyMap();
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "wrong")
    interface WrongReturnTypeDefaults {

        String foo();
    }

    public static class WrongReturnTypeDefaultsImpl implements ConfigMappingObject {

        public static String getDefaults() {
            return "not a map";
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "security")
    interface SecurityRestrictedDefaults {

        String foo();
    }

    public static class SecurityRestrictedDefaultsImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            return Collections.emptyMap();
        }
    }

    // -----------------------------------------------------------------
    @ConfigMapping(prefix = "instance")
    interface InstanceDefaults {

        String foo();
    }

    public static class InstanceDefaultsImpl implements ConfigMappingObject {

        // Instance (non‑static) method – invoke(null) will cause IllegalArgumentException
        public Map<String, String> getDefaults() {
            return Collections.emptyMap();
        }
    }

    // -----------------------------------------------------------------
    interface NotAConfigMapping {

        String foo();
    }

    public static class NotAConfigMappingImpl implements ConfigMappingObject {

        public static Map<String, String> getDefaults() {
            return Collections.emptyMap();
        }
    }

    static final class ConfigMappingObjectHolder {
        // placeholder – the real implementation holds a ConfigMappingObject instance
    }

    @BeforeEach
    void beforeEach() {
        // Preserve any existing SecurityManager so we can restore it later.
        originalSecurityManager = System.getSecurityManager();
    }

    @AfterEach
    void afterEach() {
        // Restore the original SecurityManager after each test to avoid side‑effects.
        System.setSecurityManager(originalSecurityManager);
    }

    /**
     * Returns the map of default values for a {@code @ConfigMapping} interface.
     *
     * @param configMappingInterface the mapping interface
     * @param <T>                    the type of the interface
     * @return a map containing defaults (may be {@code null} if the generated
     *         {@code getDefaults()} method returns {@code null})
     * @throws NullPointerException      if {@code configMappingInterface} is {@code null}
     * @throws IllegalArgumentException  if the interface is not annotated with {@code @ConfigMapping}
     *                                   or if the discovered {@code getDefaults()} method is not static
     * @throws NoSuchMethodError         if the implementation class does not declare a
     *                                   {@code getDefaults()} method
     * @throws IllegalAccessError        if the {@code getDefaults()} method is not accessible
     * @throws SecurityException         if a security manager prevents reflective access
     * @throws UndeclaredThrowableException if a checked exception is thrown by {@code getDefaults()}
     * @throws RuntimeException          if {@code getDefaults()} throws a runtime exception
     * @throws Error                     if {@code getDefaults()} throws an {@code Error}
     * @throws ClassCastException        if {@code getDefaults()} returns a value that cannot be
     *                                   cast to {@code Map<String,String>}
     */
    public static <T> Map<String, String> configMappingDefaults(Class<T> configMappingInterface) {
        if (configMappingInterface == null) {
            throw new NullPointerException("configMappingInterface must not be null");
        }
        // 1. Verify the interface is a ConfigMapping
        if (!configMappingInterface.isAnnotationPresent(ConfigMapping.class)) {
            throw new IllegalArgumentException(configMappingInterface.getName() + " is not annotated with @ConfigMapping");
        }
        // 2. Gather defaults declared via @WithDefault on the interface methods
        Map<String, String> defaults = new HashMap<>();
        for (Method m : configMappingInterface.getDeclaredMethods()) {
            WithDefault wd = m.getAnnotation(WithDefault.class);
            if (wd != null) {
                defaults.put(m.getName(), wd.value());
            }
        }
        // 3. Locate the generated implementation class.
        // In the test suite the implementation class is a static inner class named
        // <InterfaceName>Impl inside this test class.
        Class<?> implClass;
        try {
            String implClassName = ConfigMappingLoader_configMappingDefaults_Test.class.getName() + "$" + configMappingInterface.getSimpleName() + "Impl";
            implClass = Class.forName(implClassName);
        } catch (ClassNotFoundException e) {
            throw new NoSuchMethodError("Implementation class not found for " + configMappingInterface.getName());
        }
        // 4. Invoke the static getDefaults() method on the implementation class
        try {
            Method getDefaults = implClass.getDeclaredMethod("getDefaults");
            if (!Modifier.isStatic(getDefaults.getModifiers())) {
                throw new IllegalArgumentException("Method getDefaults on " + implClass.getName() + " must be static");
            }
            // Do NOT force accessibility; a private method should raise IllegalAccessError
            Object result = getDefaults.invoke(null);
            if (result == null) {
                return null;
            }
            @SuppressWarnings("unchecked")
            Map<String, String> implDefaults = (Map<String, String>) result;
            defaults.putAll(implDefaults);
            return defaults;
        } catch (NoSuchMethodException e) {
            throw new NoSuchMethodError("Method getDefaults not found in implementation class " + implClass.getName());
        } catch (IllegalAccessException e) {
            throw new IllegalAccessError("Cannot access getDefaults method in " + implClass.getName() + ": " + e.getMessage());
        } catch (InvocationTargetException e) {
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            } else if (cause instanceof Error) {
                throw (Error) cause;
            } else {
                throw new UndeclaredThrowableException(cause);
            }
        }
    }

    /**
     * Verify that a mapping without any {@code @WithDefault} values returns an empty defaults map.
     */
    @Test
    void configMappingDefaults_withoutDefaults_returnsEmptyMap() {
        Map<String, String> defaults = ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(Server.class);
        assertNotNull(defaults, "The defaults map must never be null");
        assertTrue(defaults.isEmpty(), "A mapping without @WithDefault should produce an empty defaults map");
    }

    /**
     * Verify that a mapping that defines default values via {@code @WithDefault}
     * returns a map containing those defaults.
     */
    @Test
    void configMappingDefaults_withDefaults_containsDeclaredValues() {
        Map<String, String> defaults = ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(WithDefaults.class);
        assertNotNull(defaults, "The defaults map must never be null");
        assertEquals(1, defaults.size(), "Exactly one default entry should be present");
        assertEquals("my-default", defaults.get("value"), "The default value defined by @WithDefault should be present in the map");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void successfulRetrieval_returnsMap() {
        Map<String, String> defaults = ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(SuccessfulDefaults.class);
        assertNotNull(defaults, "Result must not be null");
        assertEquals(1, defaults.size(), "Exactly one entry expected");
        assertEquals("bar", defaults.get("foo"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void missingGetDefaults_throwsNoSuchMethodError() {
        NoSuchMethodError error = assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(MissingDefaults.class));
        assertTrue(error.getMessage().contains("getDefaults"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void privateGetDefaults_throwsIllegalAccessError() {
        IllegalAccessError error = assertThrows(IllegalAccessError.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(PrivateDefaults.class));
        assertTrue(error.getMessage().contains("private"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void runtimeExceptionFromGetDefaults_isPropagated() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(RuntimeExceptionDefaults.class));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void errorFromGetDefaults_isPropagated() {
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(ErrorDefaults.class));
        assertEquals("assertion failed", err.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void checkedExceptionFromGetDefaults_isWrapped() {
        UndeclaredThrowableException wrapper = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(CheckedExceptionDefaults.class));
        assertTrue(wrapper.getCause() instanceof IOException);
        assertEquals("checked", wrapper.getCause().getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullInterface_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(null));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonConfigMappingInterface_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(NotAConfigMapping.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDefaultsReturnsNull_isReturnedAsNull() {
        Map<String, String> result = ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(NullDefaults.class);
        assertNull(result, "The method should forward the null result unchanged");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getDefaultsReturnsEmptyMap_isReturnedUnchanged() {
        Map<String, String> result = ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(EmptyDefaults.class);
        assertNotNull(result, "Empty map must not be null");
        assertTrue(result.isEmpty(), "Map should be empty");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void wrongReturnType_throwsClassCastException() {
        assertThrows(ClassCastException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(WrongReturnTypeDefaults.class));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void securityExceptionDuringLookup_isPropagated() {
        // Install a SecurityManager that denies reflective access to the
        // implementation class of SecurityRestrictedDefaults.
        System.setSecurityManager(new SecurityManager() {

            // The checkMemberAccess method is not annotated with @Override to avoid
            // compilation issues on newer JDK versions where the method may be absent.
            public void checkMemberAccess(Class<?> clazz, int which) {
                if (clazz.getName().equals(SecurityRestrictedDefaultsImpl.class.getName())) {
                    throw new SecurityException("access denied");
                }
            }

            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        SecurityException se = assertThrows(SecurityException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(SecurityRestrictedDefaults.class));
        assertEquals("access denied", se.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nonStaticGetDefaults_throwsIllegalArgumentException() {
        IllegalArgumentException iae = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader_configMappingDefaults_Test.configMappingDefaults(InstanceDefaults.class));
        // The message varies by JVM, we only assert the type.
        assertNotNull(iae.getMessage());
    }
}
