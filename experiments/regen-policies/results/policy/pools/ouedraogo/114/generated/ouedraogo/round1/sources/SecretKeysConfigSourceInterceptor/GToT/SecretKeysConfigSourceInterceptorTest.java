package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /**
     * Simple in‑memory implementation of {@link ConfigSourceInterceptorContext}
     * that returns values from a supplied map and iterates over its keys.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, ConfigValue> values;

        SimpleContext(Map<String, ConfigValue> values) {
            this.values = new HashMap<>(values);
        }

        @Override
        public ConfigValue proceed(String name) {
            return values.get(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests – delegate to {@code proceed}
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }
    }

    /**
     * Helper that creates a {@link ConfigValue} using the public builder API.
     */
    private static ConfigValue configValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getValue(..)                                                */
    /* --------------------------------------------------------------------- */

    @Test
    public void getValue_whenNotLocked_shouldReturnProceededValue() {
        // Arrange – interceptor with a secret that should be ignored because the lock is off
        Set<String> secrets = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        ConfigValue expected = configValue("some.key", "someValue");
        Map<String, ConfigValue> map = Collections.singletonMap("some.key", expected);
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        // Act
        ConfigValue result = interceptor.getValue(ctx, "some.key");

        // Assert
        assertSame("When the lock is not engaged the value must be forwarded unchanged",
                expected, result);
    }

    @Test
    public void getValue_whenLockedAndNameIsSecret_shouldThrowSecurityException() {
        Set<String> secrets = new HashSet<>(Collections.singletonList("top.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Mock static call SecretKeys.isLocked() → true
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            // Context does not matter – the method must fail before it is consulted
            ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

            // Act & Assert
            try {
                interceptor.getValue(ctx, "top.secret");
                fail("Expected SecurityException because the secret key is accessed while locked");
            } catch (SecurityException e) {
                // Expected – verify that the exception message comes from ConfigMessages.notAllowed
                String expectedMsg = ConfigMessages.msg.notAllowed("top.secret").getMessage();
                assertThat(e.getMessage(), is(expectedMsg));
            }
        }
    }

    @Test
    public void getValue_whenLockedAndNameIsNotSecret_shouldReturnProceededValue() {
        Set<String> secrets = new HashSet<>(Collections.singletonList("top.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            ConfigValue expected = configValue("normal.key", "normalValue");
            Map<String, ConfigValue> map = Collections.singletonMap("normal.key", expected);
            ConfigSourceInterceptorContext ctx = new SimpleContext(map);

            ConfigValue result = interceptor.getValue(ctx, "normal.key");
            assertSame(expected, result);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for iterateNames(..)                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void iterateNames_whenNotLocked_shouldReturnAllNamesUnfiltered() {
        Set<String> secrets = new HashSet<>(Collections.singletonList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Map<String, ConfigValue> data = new HashMap<>();
        data.put("a", configValue("a", "1"));
        data.put("secret.key", configValue("secret.key", "2"));
        data.put("b", configValue("b", "3"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(data);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // All three names must be present because the lock is off
        assertThat(result, containsInAnyOrder("a", "secret.key", "b"));
    }

    @Test
    public void iterateNames_whenLocked_shouldFilterOutSecretKeys() {
        Set<String> secrets = new HashSet<>(Collections.singletonList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            Map<String, ConfigValue> data = new HashMap<>();
            data.put("a", configValue("a", "1"));
            data.put("secret.key", configValue("secret.key", "2"));
            data.put("b", configValue("b", "3"));
            ConfigSourceInterceptorContext ctx = new SimpleContext(data);

            Iterator<String> it = interceptor.iterateNames(ctx);
            List<String> result = new ArrayList<>();
            it.forEachRemaining(result::add);

            // The secret key must be removed from the iterator
            assertThat(result, containsInAnyOrder("a", "b"));
            assertThat(result, not(hasItem("secret.key")));
        }
    }

    @Test
    public void iterateNames_whenLockedAndNoSecretsDefined_shouldReturnAllNames() {
        Set<String> secrets = Collections.emptySet(); // no secret keys
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            Map<String, ConfigValue> data = new HashMap<>();
            data.put("x", configValue("x", "10"));
            data.put("y", configValue("y", "20"));
            ConfigSourceInterceptorContext ctx = new SimpleContext(data);

            Iterator<String> it = interceptor.iterateNames(ctx);
            List<String> result = new ArrayList<>();
            it.forEachRemaining(result::add);

            // With an empty secret set nothing is filtered out
            assertThat(result, containsInAnyOrder("x", "y"));
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests                                                       */
    /* --------------------------------------------------------------------- */

    @Test
    public void constructor_withNullSet_shouldThrowNPE() {
        try {
            new SecretKeysConfigSourceInterceptor(null);
            fail("Constructor must reject a null Set");
        } catch (NullPointerException expected) {
            // Expected behaviour – the field is final and should not accept null
        }
    }

    @Test
    public void getValue_withNullName_shouldPropagateToContext() {
        Set<String> secrets = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        ConfigValue expected = configValue(null, "nullNameValue");
        Map<String, ConfigValue> map = new HashMap<>();
        map.put(null, expected); // map allows null key for the purpose of the test
        ConfigSourceInterceptorContext ctx = new SimpleContext(map);

        ConfigValue result = interceptor.getValue(ctx, null);
        assertSame(expected, result);
    }

    @Test
    public void iterateNames_withEmptyContext_shouldReturnEmptyIterator() {
        Set<String> secrets = Collections.singleton("any.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyMap());

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse("Iterator must be empty when the underlying context has no names", it.hasNext());
    }
}
