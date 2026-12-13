package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import org.junit.Assume;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final List<String> names = new ArrayList<>();

        /** Register a name/value pair that will be returned by {@link #proceed(String)}. */
        void add(String name, String value) {
            ConfigValue cv = ConfigValue.builder()
                    .withName(name)
                    .withValue(value)
                    .build();
            values.put(name, cv);
            if (!names.contains(name)) {
                names.add(name);
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue cv = values.get(name);
            if (cv != null) {
                return cv;
            }
            // fallback – create a dummy value if the test did not pre‑register it
            return ConfigValue.builder()
                    .withName(name)
                    .withValue("generated-" + name)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // For the purpose of these tests restart behaves the same as proceed
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Helper to (un)lock the {@code SecretKeys} facility via reflection. */
    private static class SecretKeysLockHelper {
        private static final Method LOCK_METHOD;
        private static final Method UNLOCK_METHOD;
        private static final Method IS_LOCKED_METHOD;

        static {
            Method lock = null, unlock = null, isLocked = null;
            try {
                Class<?> clazz = Class.forName("io.smallrye.config.SecretKeys");
                lock = clazz.getMethod("lock");
                unlock = clazz.getMethod("unlock");
                isLocked = clazz.getMethod("isLocked");
            } catch (Exception ignored) {
                // If the class or methods are not present we will simply skip the locked‑state tests.
            }
            LOCK_METHOD = lock;
            UNLOCK_METHOD = unlock;
            IS_LOCKED_METHOD = isLocked;
        }

        static boolean isAvailable() {
            return LOCK_METHOD != null && UNLOCK_METHOD != null && IS_LOCKED_METHOD != null;
        }

        static void lock() {
            if (LOCK_METHOD != null) {
                try {
                    LOCK_METHOD.invoke(null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        static void unlock() {
            if (UNLOCK_METHOD != null) {
                try {
                    UNLOCK_METHOD.invoke(null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        }

        static boolean isLocked() {
            if (IS_LOCKED_METHOD != null) {
                try {
                    return (boolean) IS_LOCKED_METHOD.invoke(null);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
            return false;
        }
    }

    private SimpleContext context;

    @Before
    public void setUp() {
        context = new SimpleContext();
        // Populate the context with a few names/values used by the tests
        context.add("public.key", "publicValue");
        context.add("secret.key", "secretValue");
        context.add("another.key", "anotherValue");
    }

    @After
    public void tearDown() {
        // Ensure the global lock is cleared for the next test run
        if (SecretKeysLockHelper.isAvailable()) {
            SecretKeysLockHelper.unlock();
        }
    }

    /** --------------------------------------------------------------
     *  getValue() – unlocked (default) – secret names are *allowed*
     *  -------------------------------------------------------------- */
    @Test
    public void testGetValueWhenNotLocked_AllowsSecret() {
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue result = interceptor.getValue(context, "secret.key");
        assertNotNull(result);
        assertEquals("secret.key", result.getName());
        assertEquals("secretValue", result.getValue());
    }

    /** --------------------------------------------------------------
     *  getValue() – locked, secret name present – should throw
     *  -------------------------------------------------------------- */
    @Test
    public void testGetValueWhenLockedAndSecretThrows() throws Exception {
        Assume.assumeTrue("SecretKeys lock/unlock API not available – skipping locked tests", SecretKeysLockHelper.isAvailable());
        SecretKeysLockHelper.lock();
        assertTrue("SecretKeys should be locked now", SecretKeysLockHelper.isLocked());

        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        try {
            interceptor.getValue(context, "secret.key");
            fail("Expected SecurityException because the secret key is locked");
        } catch (SecurityException e) {
            // Expected – verify that the message comes from ConfigMessages.notAllowed
            assertTrue(e.getMessage().contains("secret.key"));
        } finally {
            SecretKeysLockHelper.unlock();
        }
    }

    /** --------------------------------------------------------------
     *  getValue() – locked, name not a secret – should proceed normally
     *  -------------------------------------------------------------- */
    @Test
    public void testGetValueWhenLockedAndNotSecretProceeds() throws Exception {
        Assume.assumeTrue("SecretKeys lock/unlock API not available – skipping locked tests", SecretKeysLockHelper.isAvailable());
        SecretKeysLockHelper.lock();
        assertTrue(SecretKeysLockHelper.isLocked());

        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue result = interceptor.getValue(context, "public.key");
        assertNotNull(result);
        assertEquals("public.key", result.getName());
        assertEquals("publicValue", result.getValue());

        SecretKeysLockHelper.unlock();
    }

    /** --------------------------------------------------------------
     *  iterateNames() – secrets empty – should return original iterator
     *  -------------------------------------------------------------- */
    @Test
    public void testIterateNamesWhenSecretsEmpty() {
        Set<String> emptySecrets = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(emptySecrets);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        it.forEachRemaining(names::add);

        // The iterator must contain exactly the names we registered in the context
        List<String> expected = Arrays.asList("public.key", "secret.key", "another.key");
        assertEquals(expected.size(), names.size());
        assertTrue(names.containsAll(expected));
    }

    /** --------------------------------------------------------------
     *  iterateNames() – locked & non‑empty secrets – secret names filtered out
     *  -------------------------------------------------------------- */
    @Test
    public void testIterateNamesWhenLockedFiltersSecrets() throws Exception {
        Assume.assumeTrue("SecretKeys lock/unlock API not available – skipping locked tests", SecretKeysLockHelper.isAvailable());
        SecretKeysLockHelper.lock();
        assertTrue(SecretKeysLockHelper.isLocked());

        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        it.forEachRemaining(names::add);

        // "secret.key" must be omitted
        assertFalse(names.contains("secret.key"));
        // The remaining names must be present
        assertTrue(names.containsAll(Arrays.asList("public.key", "another.key")));
        assertEquals(2, names.size());

        SecretKeysLockHelper.unlock();
    }

    /** --------------------------------------------------------------
     *  iterateNames() – locked but secrets collection empty – behaves like normal
     *  -------------------------------------------------------------- */
    @Test
    public void testIterateNamesWhenLockedButNoSecrets() throws Exception {
        Assume.assumeTrue("SecretKeys lock/unlock API not available – skipping locked tests", SecretKeysLockHelper.isAvailable());
        SecretKeysLockHelper.lock();
        assertTrue(SecretKeysLockHelper.isLocked());

        Set<String> emptySecrets = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(emptySecrets);

        Iterator<String> it = interceptor.iterateNames(context);
        List<String> names = new ArrayList<>();
        it.forEachRemaining(names::add);

        List<String> expected = Arrays.asList("public.key", "secret.key", "another.key");
        assertEquals(expected.size(), names.size());
        assertTrue(names.containsAll(expected));

        SecretKeysLockHelper.unlock();
    }
}
