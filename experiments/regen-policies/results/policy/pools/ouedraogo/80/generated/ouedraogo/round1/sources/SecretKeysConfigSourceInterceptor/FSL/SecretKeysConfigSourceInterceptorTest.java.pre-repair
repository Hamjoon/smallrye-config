package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values = new HashMap<>();
        private final Set<String> names = new LinkedHashSet<>();

        SimpleContext(String... keys) {
            for (String key : keys) {
                names.add(key);
                values.put(key, ConfigValue.builder()
                        .withName(key)
                        .withValue("value-" + key)
                        .build());
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests – just delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Utility to lock/unlock {@code SecretKeys} via reflection – works whether the library
     *  exposes {@code lock()}/{@code unlock()} or a private static boolean field. */
    private static void setSecretKeysLocked(boolean locked) {
        try {
            // Prefer a public static lock()/unlock() method if present.
            Method lockMethod = SecretKeys.class.getMethod("lock");
            Method unlockMethod = SecretKeys.class.getMethod("unlock");
            if (locked) {
                lockMethod.invoke(null);
            } else {
                unlockMethod.invoke(null);
            }
            return; // success
        } catch (NoSuchMethodException ignored) {
            // fall‑through – try field access
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke lock/unlock method on SecretKeys", e);
        }

        // No lock()/unlock() – try to set a private static boolean field (commonly named "locked")
        try {
            Field f = SecretKeys.class.getDeclaredField("locked");
            f.setAccessible(true);
            f.setBoolean(null, locked);
        } catch (Exception e) {
            throw new RuntimeException("Unable to change SecretKeys lock state via reflection", e);
        }
    }

    @Test
    public void getValueShouldPassThroughWhenUnlockedOrWhenNameIsNotSecret() {
        // Arrange – interceptor with a secret set, but SecretKeys is unlocked.
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        SimpleContext ctx = new SimpleContext("my.secret", "regular.key");

        setSecretKeysLocked(false); // ensure unlocked

        // Act & Assert – secret name is allowed because lock is false
        ConfigValue secretValue = interceptor.getValue(ctx, "my.secret");
        assertNotNull(secretValue);
        assertEquals("my.secret", secretValue.getName());

        // Act & Assert – regular name works as usual
        ConfigValue regularValue = interceptor.getValue(ctx, "regular.key");
        assertNotNull(regularValue);
        assertEquals("regular.key", regularValue.getName());
    }

    @Test
    public void getValueShouldThrowWhenLockedAndNameIsSecret() {
        // Arrange – interceptor knows about a secret key.
        Set<String> secretSet = new HashSet<>(Collections.singletonList("top.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        SimpleContext ctx = new SimpleContext("top.secret", "other.key");

        setSecretKeysLocked(true); // enable lock

        // Act & Assert – accessing a secret key must raise the SecurityException from ConfigMessages
        try {
            interceptor.getValue(ctx, "top.secret");
            fail("Expected a SecurityException because the secret key is locked");
        } catch (SecurityException e) {
            // The message should contain the offending name (implementation detail of notAllowed)
            assertTrue(e.getMessage().contains("top.secret"));
        }

        // Non‑secret keys are still allowed even when locked
        ConfigValue other = interceptor.getValue(ctx, "other.key");
        assertNotNull(other);
        assertEquals("other.key", other.getName());
    }

    @Test
    public void iterateNamesShouldFilterSecretsWhenLocked() {
        // Arrange – secret set contains "secret.one"
        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.one"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        SimpleContext ctx = new SimpleContext("secret.one", "public.one", "public.two");

        setSecretKeysLocked(true); // enable lock

        // Act
        Iterator<String> filtered = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        filtered.forEachRemaining(result::add);

        // Assert – secret name must be omitted
        assertEquals(Arrays.asList("public.one", "public.two"), result);
    }

    @Test
    public void iterateNamesShouldReturnAllWhenUnlocked() {
        // Arrange – same data as previous test but unlocked.
        Set<String> secretSet = new HashSet<>(Collections.singletonList("secret.one"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        SimpleContext ctx = new SimpleContext("secret.one", "public.one", "public.two");

        setSecretKeysLocked(false); // ensure unlocked

        // Act
        Iterator<String> all = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        all.forEachRemaining(result::add);

        // Assert – all names are present
        assertEquals(Arrays.asList("secret.one", "public.one", "public.two"), result);
    }
}
