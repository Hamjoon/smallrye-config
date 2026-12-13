package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.UndeclaredThrowableException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
// import org.eclipse.microprofile.config.inject.ConfigMapping;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_configMappingObject_Test {

    /**
     * Shared configuration used by all tests.
     */
    private static SmallRyeConfig sharedConfig;

    /**
     * Context created before each test – it is cheap to recreate.
     */
    private ConfigMappingContext context;

    /**
     * Original {@code CACHE} – saved so we can restore it after each test.
     */
//     private static ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> originalCache;

    /**
     * The mutable {@code CACHE} used by the test.
     */
//     private static ClassValue<ConfigMappingLoader.ConfigMappingObjectHolder> testCache;

    @ConfigMapping(prefix = "server")
    public interface Server {

        String host();

        int port();
    }

    /**
     * A plain class that is *not* annotated with {@code @ConfigMapping}.
     * It is used to verify that {@code configMappingObject} fails fast for
     * unsupported types.
     */
    public static class NotAMapping {
    }

    @ConfigMapping(prefix = "valid")
    interface ValidConfigMapping extends ConfigMappingObject {
    }

    static final class ValidConfigMappingImpl implements ConfigMappingObject, ValidConfigMapping {

        private final ConfigMappingContext ctx;

        public ValidConfigMappingImpl(ConfigMappingContext ctx) {
            this.ctx = ctx;
            if (ctx == null) {
                throw new NullPointerException("context is null");
            }
        }
    }

    @ConfigMapping(prefix = "noctor")
    interface NoConstructorConfigMapping extends ConfigMappingObject {
    }

    // No constructor taking ConfigMappingContext – only the default one.
    static final class NoConstructorConfigMappingImpl implements ConfigMappingObject, NoConstructorConfigMapping {

        public NoConstructorConfigMappingImpl() {
        }
    }

    @ConfigMapping(prefix = "abstract")
    interface AbstractImplConfigMapping extends ConfigMappingObject {
    }

    // Abstract implementation – cannot be instantiated.
    static abstract class AbstractImplConfigMappingImpl implements ConfigMappingObject, AbstractImplConfigMapping {

        protected final ConfigMappingContext ctx;

        public AbstractImplConfigMappingImpl(ConfigMappingContext ctx) {
            this.ctx = ctx;
        }
    }

    @ConfigMapping(prefix = "private")
    interface PrivateCtorConfigMapping extends ConfigMappingObject {
    }

    static final class PrivateCtorConfigMappingImpl implements ConfigMappingObject, PrivateCtorConfigMapping {

        private PrivateCtorConfigMappingImpl(ConfigMappingContext ctx) {
        }
    }

    @ConfigMapping(prefix = "runtime")
    interface CtorThrowsRuntimeExceptionConfigMapping extends ConfigMappingObject {
    }

    static final class CtorThrowsRuntimeExceptionConfigMappingImpl implements ConfigMappingObject, CtorThrowsRuntimeExceptionConfigMapping {

        public CtorThrowsRuntimeExceptionConfigMappingImpl(ConfigMappingContext ctx) {
            throw new IllegalStateException("boom");
        }
    }

    @ConfigMapping(prefix = "error")
    interface CtorThrowsErrorConfigMapping extends ConfigMappingObject {
    }

    static final class CtorThrowsErrorConfigMappingImpl implements ConfigMappingObject, CtorThrowsErrorConfigMapping {

        public CtorThrowsErrorConfigMappingImpl(ConfigMappingContext ctx) {
            throw new AssertionError("error!");
        }
    }

    @ConfigMapping(prefix = "checked")
    interface CtorThrowsCheckedExceptionConfigMapping extends ConfigMappingObject {
    }

    static final class CtorThrowsCheckedExceptionConfigMappingImpl implements ConfigMappingObject, CtorThrowsCheckedExceptionConfigMapping {

        public CtorThrowsCheckedExceptionConfigMappingImpl(ConfigMappingContext ctx) throws IOException {
            throw new IOException("io");
        }
    }

    @ConfigMapping(prefix = "mismatch")
    interface MismatchedInterface extends ConfigMappingObject {
    }

    // Implements only ConfigMappingObject, not the interface.
    static final class MismatchedInterfaceImpl implements ConfigMappingObject {

        public MismatchedInterfaceImpl(ConfigMappingContext ctx) {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // Build a SmallRyeConfig that knows about the {@code Server} mapping.
        // The same configuration is used for all tests – the values are
        // required only for the successful mapping test.
        sharedConfig = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("server.host", "localhost", "server.port", "8080")).withMapping(Server.class).build();
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        // remove the final modifier so we can replace the value
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(cacheField, cacheField.getModifiers() & ~Modifier.FINAL);
        originalCache = (ClassValue<?>) cacheField.get(null);
    }

    @BeforeEach
    void setupBeforeEach() {
        // The context does not need any special root‑mapping information for the
        // tests we run, therefore empty maps are sufficient.
        context = new ConfigMappingContext(sharedConfig, Collections.emptyMap(), Collections.emptyMap());
        // actually read configuration values, so an empty config is fine.
        context = new ConfigMappingContext(new SmallRyeConfigBuilder().build(), Collections.emptyMap(), Collections.emptyMap());
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current tests.
        context = null;
        // restore the original cache after each test to keep tests independent
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        cacheField.set(null, originalCache);
    }

    @AfterAll
    static void teardownAfterAll() {
        // No external resources to release – method kept for symmetry.
        sharedConfig = null;
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        cacheField.set(null, originalCache);
    }

    private void installTestCache(Class<?> implClass) throws Exception {
        // Locate the private holder class
        Class<?> holderClass = null;
        for (Class<?> c : ConfigMappingLoader.class.getDeclaredClasses()) {
            if (c.getSimpleName().equals("ConfigMappingObjectHolder")) {
                holderClass = c;
                break;
            }
        }
        if (holderClass == null) {
            throw new IllegalStateException("Unable to locate ConfigMappingObjectHolder class");
        }
        Constructor<?> ctor = holderClass.getDeclaredConstructor(Class.class);
        ctor.setAccessible(true);
        testCache = new ClassValue<Object>() {

            @Override
            protected Object computeValue(Class<?> type) {
                try {
                    return ctor.newInstance(implClass);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        Field cacheField = ConfigMappingLoader.class.getDeclaredField("CACHE");
        cacheField.setAccessible(true);
        cacheField.set(null, testCache);
    }

    @Test
    void configMappingObjectCreatesImplementation() {
        // When the method is invoked with a valid @ConfigMapping interface,
        // it must return an instance of the generated implementation class.
        Server server = ConfigMappingLoader.configMappingObject(Server.class, context);
        assertNotNull(server, "Returned instance must not be null");
        assertTrue(server instanceof Server, "Returned instance must implement the given interface");
        // The generated implementation reads from the underlying SmallRyeConfig,
        // therefore the values defined in the source must be visible.
        assertEquals("localhost", server.host());
        assertEquals(8080, server.port());
    }

    @Test
    void configMappingObjectRejectsNonMappingType() {
        // Passing a type that is not a @ConfigMapping interface should result in an
        // IllegalArgumentException – this mirrors the behaviour exercised in the
        // existing ConfigMappingLoaderTest (noArgsConstructor test).
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.configMappingObject(NotAMapping.class, context));
    }

    @Test
    void noSuchMethodErrorWhenConstructorMissing() throws Exception {
        installTestCache(NoConstructorConfigMappingImpl.class);
        assertThrows(NoSuchMethodError.class, () -> ConfigMappingLoader.configMappingObject(NoConstructorConfigMapping.class, context));
    }

    @Test
    void instantiationErrorWhenImplementationIsAbstract() throws Exception {
        installTestCache(AbstractImplConfigMappingImpl.class);
        assertThrows(InstantiationError.class, () -> ConfigMappingLoader.configMappingObject(AbstractImplConfigMapping.class, context));
    }

    @Test
    void illegalAccessErrorWhenConstructorIsPrivate() throws Exception {
        installTestCache(PrivateCtorConfigMappingImpl.class);
        assertThrows(IllegalAccessError.class, () -> ConfigMappingLoader.configMappingObject(PrivateCtorConfigMapping.class, context));
    }

    @Test
    void invocationTargetExceptionWithRuntimeExceptionCause() throws Exception {
        installTestCache(CtorThrowsRuntimeExceptionConfigMappingImpl.class);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> ConfigMappingLoader.configMappingObject(CtorThrowsRuntimeExceptionConfigMapping.class, context));
        assertEquals("boom", thrown.getMessage());
    }

    @Test
    void invocationTargetExceptionWithErrorCause() throws Exception {
        installTestCache(CtorThrowsErrorConfigMappingImpl.class);
        AssertionError thrown = assertThrows(AssertionError.class, () -> ConfigMappingLoader.configMappingObject(CtorThrowsErrorConfigMapping.class, context));
        assertEquals("error!", thrown.getMessage());
    }

    @Test
    void invocationTargetExceptionWithCheckedExceptionCause() throws Exception {
        installTestCache(CtorThrowsCheckedExceptionConfigMappingImpl.class);
        UndeclaredThrowableException thrown = assertThrows(UndeclaredThrowableException.class, () -> ConfigMappingLoader.configMappingObject(CtorThrowsCheckedExceptionConfigMapping.class, context));
        assertTrue(thrown.getUndeclaredThrowable() instanceof IOException);
        assertEquals("io", thrown.getUndeclaredThrowable().getMessage());
    }

    @Test
    void nullInterfaceTypeThrowsNullPointerException() {
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.configMappingObject(null, context));
    }

    @Test
    void nullContextPassedToConstructorThrowsNPE() throws Exception {
        installTestCache(ValidConfigMappingImpl.class);
        assertThrows(NullPointerException.class, () -> ConfigMappingLoader.configMappingObject(ValidConfigMapping.class, null));
    }

    @Test
    void classCastExceptionWhenImplementationDoesNotImplementInterface() throws Exception {
        installTestCache(MismatchedInterfaceImpl.class);
        assertThrows(ClassCastException.class, () -> ConfigMappingLoader.configMappingObject(MismatchedInterface.class, context));
    }

    @Test
    void securityExceptionWhenReflectionIsDenied() throws Exception {
        // install a normal implementation – the exception will be triggered by
        // a custom SecurityManager that denies constructor access.
        installTestCache(ValidConfigMappingImpl.class);
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkMemberAccess(Class<?> clazz, int modifiers) {
                    // deny access to the constructor of the implementation class
                    if (clazz == ValidConfigMappingImpl.class) {
                        throw new SecurityException("access denied");
                    }
                }

                @Override
                public void checkPermission(java.security.Permission perm) {
                    // allow everything else
                }
            });
            assertThrows(SecurityException.class, () -> ConfigMappingLoader.configMappingObject(ValidConfigMapping.class, context));
        } finally {
            System.setSecurityManager(original);
        }
    }
}