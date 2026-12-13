package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.UndeclaredThrowableException;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingObject_Test {

    /* --------------------------------------------------------------------- */
    private static Field CACHE_FIELD;

    private static Object ORIGINAL_CACHE;

    /* --------------------------------------------------------------------- */
    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /* --------------------------------------------------------------------- */
    interface NoConstructorMapping {

        // No @ConfigMapping annotation – the generated class will lack the
        // ConfigMappingContext constructor.
        String value();
    }

    interface SuccessfulConfig {
    }

    interface AbstractConfig {
    }

    interface PrivateConstructorConfig {
    }

    interface RuntimeExceptionConfig {
    }

    interface ErrorConfig {
    }

    interface CheckedExceptionConfig {
    }

    interface MismatchedConfig {
    }

    interface SecurityRestrictedConfig {
    }

    interface InitializerErrorConfig {
    }

    interface MissingImplConfig {
    }

    /* --------------------------------------------------------------------- */
    static class SuccessfulImpl implements ConfigMappingObject {

        public SuccessfulImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static abstract class AbstractImpl implements ConfigMappingObject {

        public AbstractImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static class PrivateConstructorImpl implements ConfigMappingObject {

        private PrivateConstructorImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static class RuntimeExceptionImpl implements ConfigMappingObject {

        public RuntimeExceptionImpl(ConfigMappingContext ctx) {
            throw new IllegalStateException("boom");
        }
    }

    static class ErrorImpl implements ConfigMappingObject {

        public ErrorImpl(ConfigMappingContext ctx) {
            throw new AssertionError("assertion error");
        }
    }

    static class CheckedExceptionImpl implements ConfigMappingObject {

        public CheckedExceptionImpl(ConfigMappingContext ctx) throws IOException {
            throw new IOException("checked");
        }
    }

    static class MismatchedImpl implements ConfigMappingObject {

        public MismatchedImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static class SecurityRestrictedImpl implements ConfigMappingObject {

        public SecurityRestrictedImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static class InitializerErrorImpl implements ConfigMappingObject {

        static {
            if (true) {
                throw new AssertionError("static init failure");
            }
        }

        public InitializerErrorImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    static class MissingImplImpl implements ConfigMappingObject {

        public MissingImplImpl(ConfigMappingContext ctx) {
            /* no‑op */
        }
    }

    // It contains a static reference to a class that does not exist.
    static class MissingDependencyHolder implements ConfigMappingObject {

        static {
            // Reference a class that the custom loader cannot find.
            try {
                Class.forName("io.smallrye.config.MissingDependency");
            } catch (ClassNotFoundException e) {
                // Convert to an Error to mimic NoClassDefFoundError during class init.
                throw new NoClassDefFoundError(e.getMessage());
            }
        }

        public MissingDependencyHolder(ConfigMappingContext ctx) {
        }
    }

    // -----------------------------------------------------------------
    static class KeyValuesConfigSource {

        static ConfigSource config(String... kv) {
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < kv.length; i += 2) {
                map.put(kv[i], kv[i + 1]);
            }
            return new ConfigSource() {

                @Override
                public Map<String, String> getProperties() {
                    return map;
                }

                @Override
                public String getValue(String propertyName) {
                    return map.get(propertyName);
                }

                @Override
                public String getName() {
                    return "KeyValuesConfigSource";
                }

                @Override
                public int getOrdinal() {
                    return 100;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return map.keySet();
                }
            };
        }
    }

    @BeforeAll
    static void captureOriginalCache() throws Exception {
        CACHE_FIELD = ConfigMappingLoader.class.getDeclaredField("CACHE");
        CACHE_FIELD.setAccessible(true);
        // No need to manipulate the internal "modifiers" field – it no longer exists on recent JDKs.
        ORIGINAL_CACHE = CACHE_FIELD.get(null);
    }

    @AfterEach
    void restoreCache() throws Exception {
        CACHE_FIELD.set(null, ORIGINAL_CACHE);
    }

    /* --------------------------------------------------------------------- */
    private void replaceCache(Class<?> interfaceType, Class<? extends ConfigMappingObject> implClass) throws Exception {
        // obtain the private holder class
        Class<?> holderClass = Class.forName("io.smallrye.config.ConfigMappingLoader$ConfigMappingObjectHolder");
        Constructor<?> holderCtor = holderClass.getDeclaredConstructor(Class.class);
        holderCtor.setAccessible(true);
        Object holderInstance = holderCtor.newInstance(implClass);
        // custom ClassValue that returns our holder for the target interface,
        // otherwise delegates to the original cache.
        ClassValue<?> customCache = new ClassValue<Object>() {

            @Override
            protected Object computeValue(Class<?> type) {
                if (type.equals(interfaceType)) {
                    return holderInstance;
                }
                try {
                    // delegate to the original cache
                    MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(ConfigMappingLoader.class, MethodHandles.lookup());
                    ClassValue<?> originalCache = (ClassValue<?>) lookup.findStaticGetter(ConfigMappingLoader.class, "CACHE", ClassValue.class).invoke();
                    return originalCache.get(type);
                } catch (Throwable t) {
                    throw new RuntimeException(t);
                }
            }
        };
        CACHE_FIELD.set(null, customCache);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectCreatesCorrectInstance() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("server.host", "localhost", "server.port", "8080")).withMapping(Server.class).build();
        Map<Class<?>, Set<String>> roots = Map.of(Server.class, Set.of(""));
        ConfigMappingContext ctx = new ConfigMappingContext(config, roots);
        Server server = ConfigMappingLoader.configMappingObject(Server.class, ctx);
        assertNotNull(server, "The mapping object must not be null");
        assertEquals("localhost", server.host(), "Host property should be read from config");
        assertEquals(8080, server.port(), "Port property should be read from config");
        Class<? extends ConfigMappingObject> implClass = ConfigMappingLoader.getImplementationClass(Server.class);
        assertTrue(implClass.isInstance(server), "The returned object must be an instance of the generated implementation class");
    }

    @Test
    void configMappingObjectMissingConstructorThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("value", "test")).build();
        Map<Class<?>, Set<String>> roots = Map.of(NoConstructorMapping.class, Set.of(""));
        ConfigMappingContext ctx = new ConfigMappingContext(config, roots);
        assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingObject(NoConstructorMapping.class, ctx), "Expected NoSuchMethodError because the implementation class lacks the required constructor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectInstantiationError() throws Exception {
        replaceCache(AbstractConfig.class, AbstractImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(InstantiationError.class, () -> ConfigMappingLoader.configMappingObject(AbstractConfig.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectIllegalAccessError() throws Exception {
        replaceCache(PrivateConstructorConfig.class, PrivateConstructorImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(IllegalAccessError.class, () -> ConfigMappingLoader.configMappingObject(PrivateConstructorConfig.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectRuntimeExceptionFromConstructor() throws Exception {
        replaceCache(RuntimeExceptionConfig.class, RuntimeExceptionImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.configMappingObject(RuntimeExceptionConfig.class, ctx));
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectErrorFromConstructor() throws Exception {
        replaceCache(ErrorConfig.class, ErrorImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        AssertionError err = assertThrows(AssertionError.class, () -> ConfigMappingLoader.configMappingObject(ErrorConfig.class, ctx));
        assertEquals("assertion error", err.getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectCheckedExceptionFromConstructor() throws Exception {
        replaceCache(CheckedExceptionConfig.class, CheckedExceptionImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingObject(CheckedExceptionConfig.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectNullInterfaceType() {
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.configMappingObject(null, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectInvalidInterfaceRunnable() {
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.configMappingObject(Runnable.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectInvalidConcreteClass() {
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.configMappingObject(String.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectCachingBehaviour() throws Exception {
        replaceCache(SuccessfulConfig.class, SuccessfulImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        SuccessfulConfig first = ConfigMappingLoader.configMappingObject(SuccessfulConfig.class, ctx);
        SuccessfulConfig second = ConfigMappingLoader.configMappingObject(SuccessfulConfig.class, ctx);
        assertEquals(first.getClass(), second.getClass(), "Both instances should have the same runtime implementation class (cache reuse)");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectClassCastException() throws Exception {
        replaceCache(MismatchedConfig.class, MismatchedImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(ClassCastException.class, () -> ConfigMappingLoader.configMappingObject(MismatchedConfig.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectSecurityException() throws Exception {
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            public void checkMemberAccess(Class<?> clazz, int which) {
                throw new SecurityException("access denied");
            }

            public void checkPermission(java.security.Permission perm) {
                // allow everything else
            }
        });
        try {
            replaceCache(SecurityRestrictedConfig.class, SecurityRestrictedImpl.class);
            ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
            assertThrows(SecurityException.class, () -> ConfigMappingLoader.configMappingObject(SecurityRestrictedConfig.class, ctx));
        } finally {
            System.setSecurityManager(original);
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectExceptionInInitializerError() throws Exception {
        replaceCache(InitializerErrorConfig.class, InitializerErrorImpl.class);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(ExceptionInInitializerError.class, () -> ConfigMappingLoader.configMappingObject(InitializerErrorConfig.class, ctx));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void configMappingObjectNoClassDefFoundError() throws Exception {
        ClassLoader faultyLoader = new ClassLoader(this.getClass().getClassLoader()) {

            @Override
            public Class<?> loadClass(String name) throws ClassNotFoundException {
                if (name.equals("io.smallrye.config.MissingDependency")) {
                    throw new ClassNotFoundException("simulated missing dependency");
                }
                return super.loadClass(name);
            }
        };
        Class<?> impl = Class.forName("io.smallrye.config.ConfigMappingLoader_configMappingObject_Test$MissingDependencyHolder", true, faultyLoader);
        replaceCache(MissingImplConfig.class, (Class<? extends ConfigMappingObject>) impl);
        ConfigMappingContext ctx = new ConfigMappingContext(null, Map.of());
        assertThrows(NoClassDefFoundError.class, () -> ConfigMappingLoader.configMappingObject(MissingImplConfig.class, ctx));
    }
}
