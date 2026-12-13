package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final List<String> names;

        SimpleContext(Map<String, ConfigValue> values, List<String> names) {
            this.values = values;
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the tests – simply delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Helper to create a {@link ConfigValue} for a given name. */
    private static ConfigValue cv(String name) {
        // The builder API of ConfigValue is not fully documented here,
        // but the typical usage is `ConfigValue.builder().withName(...).withValue(...).build()`.
        // This works with the version of SmallRye Config shipped with the test harness.
        return ConfigValue.builder()
                .withName(name)
                .withValue("value_of_" + name)
                .build();
    }

    /** Unlock the secret‑key mechanism – the real library provides `SecretKeys.unlock()`. */
    private static void unlockSecretKeys() {
        try {
            // Prefer the public API if it exists.
            SecretKeys.class.getMethod("unlock").invoke(null);
        } catch (NoSuchMethodException e) {
            // Fallback: set the private static `locked` field to false via reflection.
            try {
                java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                f.setAccessible(true);
                f.setBoolean(null, false);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to unlock SecretKeys", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to unlock SecretKeys", e);
        }
    }

    /** Lock the secret‑key mechanism – the real library provides `SecretKeys.lock()`. */
    private static void lockSecretKeys() {
        try {
            SecretKeys.class.getMethod("lock").invoke(null);
        } catch (NoSuchMethodException e) {
            // Fallback: set the private static `locked` field to true via reflection.
            try {
                java.lang.reflect.Field f = SecretKeys.class.getDeclaredField("locked");
                f.setAccessible(true);
                f.setBoolean(null, true);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to lock SecretKeys", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to lock SecretKeys", e);
        }
    }

    @Test
    public void getValueWhenUnlockedReturnsDelegateValue() {
        unlockSecretKeys();

        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("regular.prop", cv("regular.prop"));
        SimpleContext ctx = new SimpleContext(map, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "regular.prop");
        assertNotNull(result);
        assertEquals("regular.prop", result.getName());
        assertEquals("value_of_regular.prop", result.getValue());
    }

    @Test
    public void getValueWhenLockedAndNameIsSecretThrowsSecurityException() {
        lockSecretKeys();

        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("secret.password", cv("secret.password"));
        SimpleContext ctx = new SimpleContext(map, Collections.emptyList());

        try {
            interceptor.getValue(ctx, "secret.password");
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException expected) {
            // Verify that the message comes from ConfigMessages.msg.notAllowed(...)
            String expectedMsg = ConfigMessages.msg.notAllowed("secret.password").getMessage();
            assertEquals(expectedMsg, expected.getMessage());
        } finally {
            unlockSecretKeys(); // clean‑up for other tests
        }
    }

    @Test
    public void getValueWhenLockedAndNameIsNotSecretReturnsDelegateValue() {
        lockSecretKeys();

        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("regular.prop", cv("regular.prop"));
        SimpleContext ctx = new SimpleContext(map, Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "regular.prop");
        assertNotNull(result);
        assertEquals("regular.prop", result.getName());
        assertEquals("value_of_regular.prop", result.getValue());

        unlockSecretKeys(); // clean‑up
    }

    @Test
    public void iterateNamesWhenUnlockedReturnsAllNamesUnchanged() {
        unlockSecretKeys();

        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.password"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> allNames = Arrays.asList("regular.prop", "secret.password", "another.prop");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        assertEquals(allNames, result);
    }

    @Test
    public void iterateNamesWhenLockedFiltersOutSecretNames() {
        lockSecretKeys();

        Set<String> secretSet = new HashSet<>(Arrays.asList("secret.password", "api.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> allNames = Arrays.asList("regular.prop", "secret.password", "api.key", "another.prop");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        List<String> expected = Arrays.asList("regular.prop", "another.prop");
        assertEquals(expected, result);

        unlockSecretKeys(); // clean‑up
    }

    @Test
    public void iterateNamesWhenLockedAndNoSecretsReturnsOriginalIterator() {
        lockSecretKeys();

        Set<String> secretSet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> allNames = Arrays.asList("a", "b", "c");
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), allNames);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        assertEquals(allNames, result);

        unlockSecretKeys(); // clean‑up
    }

    @Test
    public void constructorAcceptsEmptySecretSetAndBehavesCorrectly() {
        unlockSecretKeys();

        Set<String> emptySet = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(emptySet);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("any.prop", cv("any.prop"));
        SimpleContext ctx = new SimpleContext(map, Arrays.asList("any.prop"));

        // getValue should never throw, even if we artificially lock (nothing is secret)
        lockSecretKeys();
        ConfigValue result = interceptor.getValue(ctx, "any.prop");
        assertNotNull(result);
        assertEquals("any.prop", result.getName());

        // iterateNames should return the same collection
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        it.forEachRemaining(names::add);
        assertEquals(Collections.singletonList("any.prop"), names);

        unlockSecretKeys();
    }
}
