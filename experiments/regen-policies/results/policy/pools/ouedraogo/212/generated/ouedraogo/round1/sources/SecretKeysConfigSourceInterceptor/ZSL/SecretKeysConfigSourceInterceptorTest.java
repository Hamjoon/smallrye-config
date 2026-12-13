package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /**
     * Helper {@link ConfigSourceInterceptorContext} implementation that delegates to supplied
     * lambdas. This avoids the need for any external mocking framework for the library interfaces.
     */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final java.util.function.Function<String, ConfigValue> proceedFn;
        private final java.util.function.Supplier<Iterator<String>> iteratorFn;

        SimpleContext(java.util.function.Function<String, ConfigValue> proceedFn,
                      java.util.function.Supplier<Iterator<String>> iteratorFn) {
            this.proceedFn = proceedFn;
            this.iteratorFn = iteratorFn;
        }

        @Override
        public ConfigValue proceed(String name) {
            return proceedFn.apply(name);
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the interceptor – simple delegation to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return iteratorFn.get();
        }
    }

    /**
     * Reset the static {@code ConfigMessages.msg} field after each test to avoid cross‑test
     * contamination.
     */
    @After
    public void resetConfigMessages() throws Exception {
        java.lang.reflect.Field f = ConfigMessages.class.getDeclaredField("msg");
        f.setAccessible(true);
        f.set(null, null);
    }

    /**
     * Test that {@code getValue} simply forwards the call to the context when the secret key
     * list does not contain the requested name and the lock is not active.
     */
    @Test
    public void testGetValueWhenNotLockedAndNotSecret() {
        Set<String> secrets = new HashSet<>(Collections.singleton("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Context that returns a ConfigValue containing the name it received.
        ConfigSourceInterceptorContext ctx = new SimpleContext(
                name -> ConfigValue.builder().withName(name).withValue("value-" + name).build(),
                () -> Collections.emptyIterator()
        );

        // By default SecretKeys.isLocked() is assumed to be false – no static mocking required.
        ConfigValue result = interceptor.getValue(ctx, "regular.key");
        assertNotNull(result);
        assertEquals("regular.key", result.getName());
        assertEquals("value-regular.key", result.getValue());
    }

    /**
     * Test that {@code getValue} throws the expected {@link SecurityException} when the
     * interceptor is locked and the requested key is declared as a secret.
     */
    @Test
    public void testGetValueWhenLockedAndSecret() throws Exception {
        Set<String> secrets = new HashSet<>(Collections.singleton("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Mock the static ConfigMessages.msg field to return a SecurityException.
        ConfigMessages mockMessages = Mockito.mock(ConfigMessages.class);
        Mockito.when(mockMessages.notAllowed(Mockito.anyString()))
                .thenAnswer(invocation -> new SecurityException("Access to secret key not allowed: " + invocation.getArgument(0)));

        java.lang.reflect.Field msgField = ConfigMessages.class.getDeclaredField("msg");
        msgField.setAccessible(true);
        msgField.set(null, mockMessages);

        // Mock SecretKeys.isLocked() to return true.
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            ConfigSourceInterceptorContext ctx = new SimpleContext(
                    name -> ConfigValue.builder().withName(name).withValue("should-not-be-used").build(),
                    () -> Collections.emptyIterator()
            );

            try {
                interceptor.getValue(ctx, "secret.key");
                fail("Expected SecurityException to be thrown");
            } catch (SecurityException e) {
                assertThat(e.getMessage(), containsString("secret.key"));
            }
        }
    }

    /**
     * Test that {@code iterateNames} returns the original iterator when the interceptor is
     * unlocked, regardless of the secret set content.
     */
    @Test
    public void testIterateNamesWhenNotLocked() {
        Set<String> secrets = new HashSet<>(Arrays.asList("a", "b"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Context that provides a known list of names.
        Set<String> supplied = new HashSet<>(Arrays.asList("a", "b", "c"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(
                name -> ConfigValue.builder().withName(name).withValue("v").build(),
                () -> supplied.iterator()
        );

        // No static mocking – SecretKeys.isLocked() is assumed false.
        Iterator<String> resultIter = interceptor.iterateNames(ctx);
        Set<String> result = new HashSet<>();
        resultIter.forEachRemaining(result::add);

        assertEquals(supplied, result);
    }

    /**
     * Test that {@code iterateNames} filters out secret keys when the interceptor is locked
     * and the secret set is not empty.
     */
    @Test
    public void testIterateNamesWhenLockedFiltersSecrets() {
        Set<String> secrets = new HashSet<>(Arrays.asList("secret1", "secret2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        // Context supplies a mixture of secret and non‑secret names.
        Set<String> supplied = new HashSet<>(Arrays.asList("secret1", "normal1", "secret2", "normal2"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(
                name -> ConfigValue.builder().withName(name).withValue("v").build(),
                () -> supplied.iterator()
        );

        // Mock SecretKeys.isLocked() to return true.
        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true);

            Iterator<String> resultIter = interceptor.iterateNames(ctx);
            Set<String> result = new HashSet<>();
            resultIter.forEachRemaining(result::add);

            // Expected to contain only the non‑secret entries.
            Set<String> expected = new HashSet<>(Arrays.asList("normal1", "normal2"));
            assertEquals(expected, result);
        }
    }

    /**
     * Test that when the secret set is empty, the interceptor never filters names,
     * even if the lock is active.
     */
    @Test
    public void testIterateNamesWhenLockedButNoSecrets() {
        Set<String> secrets = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secrets);

        Set<String> supplied = new HashSet<>(Arrays.asList("x", "y", "z"));
        ConfigSourceInterceptorContext ctx = new SimpleContext(
                name -> ConfigValue.builder().withName(name).withValue("v").build(),
                () -> supplied.iterator()
        );

        try (MockedStatic<SecretKeys> mocked = Mockito.mockStatic(SecretKeys.class)) {
            mocked.when(SecretKeys::isLocked).thenReturn(true); // lock is true, but secrets empty

            Iterator<String> resultIter = interceptor.iterateNames(ctx);
            Set<String> result = new HashSet<>();
            resultIter.forEachRemaining(result::add);

            assertEquals(supplied, result);
        }
    }
}
