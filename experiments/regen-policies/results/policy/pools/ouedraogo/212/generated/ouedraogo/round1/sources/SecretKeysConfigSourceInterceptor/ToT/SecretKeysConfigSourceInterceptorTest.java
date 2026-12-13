package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.*;

public class SecretKeysConfigSourceInterceptorTest {

    /**
     * Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * used only for the tests in this file.  It stores a map of configuration
     * values and a collection of property names that are returned by
     * {@link #iterateNames()}.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;
        private final Set<String> names;

        SimpleContext(Map<String, String> rawValues) {
            this.values = new HashMap<>();
            this.names = new LinkedHashSet<>(rawValues.keySet());
            for (Map.Entry<String, String> e : rawValues.entrySet()) {
                values.put(e.getKey(),
                        ConfigValue.builder()
                                .withName(e.getKey())
                                .withValue(e.getValue())
                                .build());
            }
        }

        @Override
        public ConfigValue proceed(String name) {
            ConfigValue cv = values.get(name);
            if (cv == null) {
                // Simulate the behaviour of a real context when a key is missing:
                // return null (the interceptor contract does not forbid it).
                return null;
            }
            return cv;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simple delegation to proceed().
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /**
     * Utility that forces {@code SecretKeys.isLocked()} to return the desired
     * boolean value by reflection.  The real {@code SecretKeys} class is part of
     * the library and contains a private static {@code boolean locked} field.
     */
    private static void setSecretKeysLocked(boolean locked) throws Exception {
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
        Field lockedField = secretKeysClass.getDeclaredField("locked");
        lockedField.setAccessible(true);
        lockedField.setBoolean(null, locked);
    }

    @Test
    public void getValue_ReturnsValue_WhenNotLockedOrNotSecret() throws Exception {
        // Arrange – unlocked state, secret set containing "my.secret"
        setSecretKeysLocked(false);
        Set<String> secrets = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, String> data = Collections.singletonMap("regular.key", "regularValue");
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "regular.key");

        // Assert
        assertNotNull("Result must not be null", result);
        assertEquals("regular.key", result.getName());
        assertEquals("regularValue", result.getValue());
    }

    @Test
    public void getValue_ThrowsSecurityException_WhenLockedAndSecret() throws Exception {
        // Arrange – locked state, secret set containing "my.secret"
        setSecretKeysLocked(true);
        Set<String> secrets = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, String> data = Collections.singletonMap("my.secret", "topSecret");
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        // Act & Assert
        try {
            interceptor.getValue(ctx, "my.secret");
            fail("Expected SecurityException to be thrown");
        } catch (SecurityException e) {
            // expected – message comes from ConfigMessages.notAllowed(...)
            assertTrue(e.getMessage().contains("my.secret"));
        }
    }

    @Test
    public void iterateNames_FiltersSecrets_WhenLockedAndSecretsNotEmpty() throws Exception {
        // Arrange – locked state, secret set containing "secret.key"
        setSecretKeysLocked(true);
        Set<String> secrets = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("a", "valueA");
        data.put("secret.key", "shouldBeFiltered");
        data.put("b", "valueB");
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Assert – secret.key must be missing
        assertEquals(Arrays.asList("a", "b"), result);
    }

    @Test
    public void iterateNames_ReturnsAll_WhenUnlockedEvenIfSecretsPresent() throws Exception {
        // Arrange – unlocked state, secret set non‑empty
        setSecretKeysLocked(false);
        Set<String> secrets = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("a", "valueA");
        data.put("secret.key", "valueSecret");
        data.put("b", "valueB");
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Assert – all names are present
        assertEquals(Arrays.asList("a", "secret.key", "b"), result);
    }

    @Test
    public void iterateNames_ReturnsAll_WhenLockedButSecretSetIsEmpty() throws Exception {
        // Arrange – locked state, but secret set is empty
        setSecretKeysLocked(true);
        Set<String> secrets = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, String> data = new LinkedHashMap<>();
        data.put("x", "1");
        data.put("y", "2");
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Assert – iterator is unchanged
        assertEquals(Arrays.asList("x", "y"), result);
    }

    @Test
    public void getValue_ReturnsNull_WhenUnderlyingContextReturnsNull() throws Exception {
        // Arrange – unlocked, secret set does not contain the queried key
        setSecretKeysLocked(false);
        Set<String> secrets = new HashSet<>(Arrays.asList("s"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Context that knows nothing about "missing.key"
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        // Act
        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        // Assert – delegated null is propagated
        assertNull(result);
    }
}
