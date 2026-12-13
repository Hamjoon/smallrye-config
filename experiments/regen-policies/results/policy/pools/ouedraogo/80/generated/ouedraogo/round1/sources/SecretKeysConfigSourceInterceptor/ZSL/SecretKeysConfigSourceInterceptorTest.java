package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /**
     * Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * that stores a map of name → {@link ConfigValue}.  The {@code proceed}
     * method returns the value from the map and {@code iterateNames} returns
     * an iterator over the map's key set.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue v = values.get(name);
            if (v == null) {
                throw new IllegalArgumentException("No value for name: " + name);
            }
            return v;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for these tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.unmodifiableSet(values.keySet()).iterator();
        }
    }

    /**
     * Helper to create a {@link ConfigValue} with only the mandatory fields
     * (name and value).  The actual builder API in SmallRye Config provides
     * many optional fields; for the purpose of these tests the minimal
     * representation is sufficient.
     */
    private static ConfigValue configValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    @Test
    public void getValue_whenLockIsOff_returnsProceededValue() {
        // Arrange – lock disabled, any key should be allowed
        SecretKeys.unlock(); // make sure the lock is off
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("regular.key", configValue("regular.key", "regularValue"));
        SimpleContext ctx = new SimpleContext(map);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "regular.key");

        // Assert
        assertSame("When unlocked, the interceptor must delegate to context.proceed()", map.get("regular.key"), result);
    }

    @Test
    public void getValue_whenLockIsOn_andKeyIsSecret_throwsSecurityException() {
        // Arrange – lock enabled, the key is declared secret
        SecretKeys.lock();
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("my.secret", configValue("my.secret", "topSecret"));
        SimpleContext ctx = new SimpleContext(map);

        // Act & Assert
        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected a SecurityException to be thrown for a locked secret key");
        } catch (SecurityException e) {
            // The message comes from ConfigMessages.msg.notAllowed(name)
            assertThat(e.getMessage(), containsString("my.secret"));
        } finally {
            SecretKeys.unlock(); // clean up for other tests
        }
    }

    @Test
    public void getValue_whenLockIsOn_andKeyIsNotSecret_returnsProceededValue() {
        // Arrange – lock enabled but the key is not a secret
        SecretKeys.lock();
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("normal.key", configValue("normal.key", "normalValue"));
        SimpleContext ctx = new SimpleContext(map);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "normal.key");

        // Assert
        assertSame("Non‑secret keys must be processed normally even when locked", map.get("normal.key"), result);
        SecretKeys.unlock(); // clean up
    }

    @Test
    public void iterateNames_whenLockIsOff_returnsAllNamesUnfiltered() {
        // Arrange – lock disabled
        SecretKeys.unlock();
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("secret.one");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("a", configValue("a", "1"));
        map.put("b", configValue("b", "2"));
        map.put("secret.one", configValue("secret.one", "s"));
        SimpleContext ctx = new SimpleContext(map);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Assert – all original keys must be present
        assertEquals("All keys should be returned when the lock is off", map.keySet(), result);
    }

    @Test
    public void iterateNames_whenLockIsOn_filtersOutSecretKeys() {
        // Arrange – lock enabled and we have both secret and non‑secret keys
        SecretKeys.lock();
        Set<String> secretKeys = new HashSet<>();
        secretKeys.add("secret.one");
        secretKeys.add("secret.two");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("public.one", configValue("public.one", "pub1"));
        map.put("public.two", configValue("public.two", "pub2"));
        map.put("secret.one", configValue("secret.one", "s1"));
        map.put("secret.two", configValue("secret.two", "s2"));
        SimpleContext ctx = new SimpleContext(map);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Expected set = original keys minus the secret ones
        Set<String> expected = new HashSet<>(map.keySet());
        expected.removeAll(secretKeys);

        // Assert
        assertEquals("Secret keys must be filtered out when the lock is on", expected, result);
        SecretKeys.unlock(); // clean up
    }

    @Test
    public void iterateNames_whenLockIsOn_andNoSecrets_returnsAllNames() {
        // Arrange – lock enabled but the interceptor was constructed with an empty secret set
        SecretKeys.lock();
        Set<String> secretKeys = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretKeys);

        Map<String, ConfigValue> map = new HashMap<>();
        map.put("x", configValue("x", "X"));
        map.put("y", configValue("y", "Y"));
        SimpleContext ctx = new SimpleContext(map);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        while (it.hasNext()) {
            result.add(it.next());
        }

        // Assert – nothing to filter, all names must be present
        assertEquals("When there are no secret keys, iterator should contain every name", map.keySet(), result);
        SecretKeys.unlock(); // clean up
    }
}
