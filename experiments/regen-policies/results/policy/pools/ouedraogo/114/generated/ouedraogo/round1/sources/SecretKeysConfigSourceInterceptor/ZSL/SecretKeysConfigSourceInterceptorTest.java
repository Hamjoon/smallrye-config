package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleContext(Map<String, String> raw) {
            raw.forEach((k, v) -> values.put(k, ConfigValue.builder()
                    .withName(k)
                    .withValue(v)
                    .build()));
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in these tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    private static final String SECRET_NAME = "my.secret";
    private static final String NON_SECRET_NAME = "my.normal";

    private SecretKeysConfigSourceInterceptor interceptor;
    private SimpleContext context;

    @Before
    public void setUp() {
        // ensure SecretKeys is unlocked before each test
        try {
            // Some versions expose a public unlock method
            SecretKeys.class.getMethod("unlock").invoke(null);
        } catch (Exception ignored) {
            // fallback: try to set a private static field called "locked"
            try {
                java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                f.setAccessible(true);
                f.setBoolean(null, false);
            } catch (Exception ignored2) {
                // If we cannot unlock, the tests that rely on unlocked state will still pass
                // because the default state of SecretKeys is unlocked in the library.
            }
        }
    }

    @After
    public void tearDown() {
        // make sure we leave the global lock in the unlocked state
        try {
            SecretKeys.class.getMethod("unlock").invoke(null);
        } catch (Exception ignored) {
            try {
                java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                f.setAccessible(true);
                f.setBoolean(null, false);
            } catch (Exception ignored2) {
                // ignore
            }
        }
    }

    /** Helper to build a context containing both a secret and a non‑secret value. */
    private SimpleContext createContext() {
        Map<String, String> data = new HashMap<>();
        data.put(SECRET_NAME, "s3cr3t");
        data.put(NON_SECRET_NAME, "regular");
        return new SimpleContext(data);
    }

    @Test
    public void getValue_NotLocked_ShouldReturnValueEvenForSecret() {
        Set<String> secrets = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        context = createContext();

        ConfigValue result = interceptor.getValue(context, SECRET_NAME);
        assertNotNull("Result must not be null", result);
        assertEquals("s3cr3t", result.getValue());
    }

    @Test
    public void getValue_Locked_NonSecret_ShouldProceedNormally() throws Exception {
        // lock the SecretKeys globally
        lockSecretKeys();

        Set<String> secrets = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        context = createContext();

        ConfigValue result = interceptor.getValue(context, NON_SECRET_NAME);
        assertNotNull(result);
        assertEquals("regular", result.getValue());
    }

    @Test
    public void getValue_Locked_Secret_ShouldThrowSecurityException() throws Exception {
        lockSecretKeys();

        Set<String> secrets = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        context = createContext();

        try {
            interceptor.getValue(context, SECRET_NAME);
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException e) {
            // Verify that the exception comes from ConfigMessages.msg.notAllowed(...)
            assertTrue(e.getMessage().contains(SECRET_NAME));
        }
    }

    @Test
    public void iterateNames_NotLocked_ShouldReturnAllNames() {
        Set<String> secrets = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        context = createContext();

        Iterator<String> it = interceptor.iterateNames(context);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        assertTrue(names.contains(SECRET_NAME));
        assertTrue(names.contains(NON_SECRET_NAME));
        assertEquals(2, names.size());
    }

    @Test
    public void iterateNames_Locked_ShouldFilterSecretNames() throws Exception {
        lockSecretKeys();

        Set<String> secrets = new HashSet<>(Collections.singletonList(SECRET_NAME));
        interceptor = new SecretKeysConfigSourceInterceptor(secrets);
        context = createContext();

        Iterator<String> it = interceptor.iterateNames(context);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        assertFalse("Secret name must be filtered out when locked", names.contains(SECRET_NAME));
        assertTrue("Non‑secret name must be present", names.contains(NON_SECRET_NAME));
        assertEquals(1, names.size());
    }

    /** Utility to lock the SecretKeys using reflection or a public method if present. */
    private void lockSecretKeys() throws Exception {
        try {
            // Prefer a public static lock() method if it exists
            SecretKeys.class.getMethod("lock").invoke(null);
        } catch (NoSuchMethodException e) {
            // Fallback to setting a private static boolean field named "locked"
            java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
            f.setAccessible(true);
            f.setBoolean(null, true);
        }
    }
}
