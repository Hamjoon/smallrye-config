package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link SecretKeysConfigSourceInterceptor}.
 *
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Normal operation when secret‑key checking is disabled.</li>
 *   <li>Behaviour when secret‑key checking is enabled and the requested key is a secret.</li>
 *   <li>Behaviour when secret‑key checking is enabled and the requested key is not a secret.</li>
 *   <li>Iterating over configuration property names while secret‑key checking is disabled.</li>
 *   <li>Iterating over configuration property names while secret‑key checking is enabled – secret names must be filtered out.</li>
 * </ul>
 * </p>
 *
 * <p>
 * A minimal {@code SecretKeys} helper is defined inside the test (same package) to control the lock state.
 * This avoids any dependency on the real {@code SecretKeys} implementation which is not part of the supplied sources.
 * </p>
 */
public class SecretKeysConfigSourceInterceptorTest {

    /** Simple stand‑in for the real {@code SecretKeys} class. */
    public static class SecretKeys {
        private static boolean locked = false;

        public static boolean isLocked() {
            return locked;
        }

        public static void setLocked(boolean value) {
            locked = value;
        }
    }

    private ConfigSourceInterceptorContext unlockedContext;
    private ConfigSourceInterceptorContext lockedContext;
    private ConfigValue dummyValue;

    @Before
    public void setUp() {
        // ---- common dummy ConfigValue (mocked) ---------------------------------
        dummyValue = mock(ConfigValue.class);
        when(dummyValue.getName()).thenReturn("dummy");
        when(dummyValue.getValue()).thenReturn("value");

        // ---- unlocked context (SecretKeys.isLocked() == false) -----------------
        unlockedContext = mock(ConfigSourceInterceptorContext.class);
        when(unlockedContext.proceed(anyString())).thenReturn(dummyValue);
        when(unlockedContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // ---- locked context (SecretKeys.isLocked() == true) --------------------
        lockedContext = mock(ConfigSourceInterceptorContext.class);
        when(lockedContext.proceed(anyString())).thenReturn(dummyValue);
        // iterator will be stubbed per test that needs it
    }

    @After
    public void tearDown() {
        // Ensure the lock is cleared for other tests.
        SecretKeys.setLocked(false);
    }

    /** Helper to create an interceptor with the supplied secret‑key set. */
    private SecretKeysConfigSourceInterceptor interceptorWithSecrets(String... secretKeys) {
        Set<String> secrets = new HashSet<>(Arrays.asList(secretKeys));
        return new SecretKeysConfigSourceInterceptor(secrets);
    }

    // -------------------------------------------------------------------------
    // getValue() tests
    // -------------------------------------------------------------------------

    @Test
    public void getValue_Unlocked_AllowsAccess() {
        SecretKeys.setLocked(false);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets("my.secret");

        ConfigValue result = interceptor.getValue(unlockedContext, "my.secret");

        // Should simply delegate to the context
        assertSame("When unlocked, interceptor must delegate to context.proceed()", dummyValue, result);
        verify(unlockedContext, times(1)).proceed("my.secret");
    }

    @Test
    public void getValue_Locked_SecretKeyThrows() {
        SecretKeys.setLocked(true);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets("my.secret");

        // The interceptor should raise the SecurityException defined in ConfigMessages
        try {
            interceptor.getValue(lockedContext, "my.secret");
            fail("Expected SecurityException for a locked secret key");
        } catch (SecurityException e) {
            // Expected path – verify the message contains the key name (implementation detail)
            assertThat(e.getMessage(), containsString("my.secret"));
        }

        // No delegation to the underlying context must happen
        verify(lockedContext, never()).proceed(anyString());
    }

    @Test
    public void getValue_Locked_NonSecretKeyAllowed() {
        SecretKeys.setLocked(true);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets("my.secret");

        ConfigValue result = interceptor.getValue(lockedContext, "regular.key");

        assertSame("Non‑secret keys must be allowed even when locked", dummyValue, result);
        verify(lockedContext, times(1)).proceed("regular.key");
    }

    // -------------------------------------------------------------------------
    // iterateNames() tests
    // -------------------------------------------------------------------------

    @Test
    public void iterateNames_Unlocked_ReturnsOriginalIterator() {
        SecretKeys.setLocked(false);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets("secret.one");

        // Prepare a concrete iterator to be returned by the context
        Set<String> names = new HashSet<>(Arrays.asList("a", "b", "c"));
        Iterator<String> originalIt = names.iterator();
        when(unlockedContext.iterateNames()).thenReturn(originalIt);

        Iterator<String> resultIt = interceptor.iterateNames(unlockedContext);

        // The iterator returned by the interceptor must be the same instance
        assertSame("When unlocked, iterator should be passed through unchanged", originalIt, resultIt);
        // Exhaust the iterator to ensure it yields the expected elements
        Set<String> collected = new HashSet<>();
        resultIt.forEachRemaining(collected::add);
        assertEquals(names, collected);
    }

    @Test
    public void iterateNames_Locked_FiltersOutSecretKeys() {
        SecretKeys.setLocked(true);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets("secret.one", "secret.two");

        // Context provides a mixture of secret and non‑secret names
        Set<String> allNames = new HashSet<>(Arrays.asList(
                "secret.one", "secret.two", "normal.one", "normal.two"));
        Iterator<String> ctxIt = allNames.iterator();
        when(lockedContext.iterateNames()).thenReturn(ctxIt);

        Iterator<String> resultIt = interceptor.iterateNames(lockedContext);

        // Collect the names produced by the interceptor
        Set<String> filtered = new HashSet<>();
        resultIt.forEachRemaining(filtered::add);

        // Expected set contains only the non‑secret entries
        Set<String> expected = new HashSet<>(Arrays.asList("normal.one", "normal.two"));
        assertEquals("Secret keys must be removed from the iterator when locked", expected, filtered);
    }

    @Test
    public void iterateNames_Locked_NoSecrets_ReturnsAllNames() {
        SecretKeys.setLocked(true);
        SecretKeysConfigSourceInterceptor interceptor = interceptorWithSecrets(); // empty secret set

        Set<String> allNames = new HashSet<>(Arrays.asList("a", "b"));
        when(lockedContext.iterateNames()).thenReturn(allNames.iterator());

        Iterator<String> resultIt = interceptor.iterateNames(lockedContext);

        Set<String> collected = new HashSet<>();
        resultIt.forEachRemaining(collected::add);
        assertEquals("When there are no secret keys, iterator must be unchanged", allNames, collected);
    }
}
