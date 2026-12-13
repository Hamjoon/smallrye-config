package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final Set<String> nameSet = new LinkedHashSet<>();

        /** Registers a configuration property for the context. */
        void add(String name, String value) {
            ConfigValue cv = ConfigValue.builder()
                    .withName(name)
                    .withValue(value)
                    .build();
            values.put(name, cv);
            nameSet.add(name);
        }

        @Override
        public ConfigValue proceed(String name) {
            // In real implementation a missing value would be null – we mimic that.
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameSet.iterator();
        }
    }

    /** Helper to (un)lock the {@link SecretKeys} mechanism via reflection. */
    private static class SecretKeysLockHelper {
        private static final Class<?> SECRET_KEYS_CLASS;
        private static final Method LOCK_METHOD;
        private static final Method UNLOCK_METHOD;
        private static final java.lang.reflect.Field LOCKED_FIELD;

        static {
            Class<?> cls = null;
            Method lockM = null;
            Method unlockM = null;
            java.lang.reflect.Field fld = null;
            try {
                cls = Class.forName("io.smallrye.config.SecretKeys");
                // Prefer public static lock()/unlock() if they exist.
                try {
                    lockM = cls.getMethod("lock");
                } catch (NoSuchMethodException ignored) {
                }
                try {
                    unlockM = cls.getMethod("unlock");
                } catch (NoSuchMethodException ignored) {
                }
                // If no methods, try a private static boolean field named "locked".
                if (lockM == null) {
                    fld = cls.getDeclaredField("locked");
                    fld.setAccessible(true);
                }
            } catch (ClassNotFoundException | NoSuchFieldException e) {
                // If the class does not exist the tests will fail – rethrow as runtime.
                throw new RuntimeException(e);
            }
            SECRET_KEYS_CLASS = cls;
            LOCK_METHOD = lockM;
            UNLOCK_METHOD = unlockM;
            LOCKED_FIELD = fld;
        }

        static void lock() {
            try {
                if (LOCK_METHOD != null) {
                    LOCK_METHOD.invoke(null);
                } else if (LOCKED_FIELD != null) {
                    LOCKED_FIELD.setBoolean(null, true);
                } else {
                    throw new IllegalStateException("Unable to lock SecretKeys");
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        static void unlock() {
            try {
                if (UNLOCK_METHOD != null) {
                    UNLOCK_METHOD.invoke(null);
                } else if (LOCKED_FIELD != null) {
                    LOCKED_FIELD.setBoolean(null, false);
                } else {
                    // If there is no unlock method/field we simply ignore – the lock state
                    // will be cleared by calling lock() again in the next test.
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // Populate with a few entries – both secret and non‑secret.
        context.add("db.password", "secret123");
        context.add("app.name", "TestApp");
        context.add("api.key", "apikeyvalue");
        // Ensure SecretKeys starts unlocked.
        SecretKeysLockHelper.unlock();
    }

    @After
    public void tearDown() {
        // Return to unlocked state so other tests are not affected.
        SecretKeysLockHelper.unlock();
    }

    @Test
    public void getValue_Unlocked_ShouldDelegateToContext() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("db.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        // SecretKeys is unlocked – interceptor must simply forward.
        ConfigValue result = interceptor.getValue(context, "db.password");
        assertNotNull(result);
        assertThat(result.getName(), is("db.password"));
        assertThat(result.getValue(), is("secret123"));
    }

    @Test
    public void getValue_Locked_SecretKey_ShouldThrowSecurityException() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("db.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        // Switch the global lock on.
        SecretKeysLockHelper.lock();

        try {
            interceptor.getValue(context, "db.password");
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException expected) {
            // Verify the message comes from ConfigMessages.notAllowed (implementation specific)
            assertThat(expected.getMessage(), notNullValue());
        } finally {
            SecretKeysLockHelper.unlock();
        }
    }

    @Test
    public void getValue_Locked_NonSecret_ShouldDelegate() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("db.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        SecretKeysLockHelper.lock();

        ConfigValue result = interceptor.getValue(context, "app.name");
        assertNotNull(result);
        assertThat(result.getName(), is("app.name"));
        assertThat(result.getValue(), is("TestApp"));

        SecretKeysLockHelper.unlock();
    }

    @Test
    public void iterateNames_Unlocked_ShouldReturnAllNamesUnchanged() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("db.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // All three names should be present, order preserved.
        assertThat(names, contains("db.password", "app.name", "api.key"));
    }

    @Test
    public void iterateNames_Locked_ShouldFilterSecretNames() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("db.password", "api.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        SecretKeysLockHelper.lock();

        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        // Only the non‑secret name should survive.
        assertThat(names, contains("app.name"));
        assertThat(names, not(hasItem("db.password")));
        assertThat(names, not(hasItem("api.key")));

        SecretKeysLockHelper.unlock();
    }

    @Test
    public void iterateNames_Locked_NoSecretsConfigured_ShouldReturnAllNames() {
        // Empty secret set – even when locked, nothing is filtered.
        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        SecretKeysLockHelper.lock();

        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        iterator.forEachRemaining(names::add);

        assertThat(names, contains("db.password", "app.name", "api.key"));

        SecretKeysLockHelper.unlock();
    }
}
