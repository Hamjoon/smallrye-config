package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple stub implementation of {@link ConfigSourceInterceptorContext}. */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> namesIterator;
        private final ConfigValue valueToReturn;
        private String proceededName;

        StubContext(Iterator<String> namesIterator, ConfigValue valueToReturn) {
            this.namesIterator = namesIterator;
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue proceed(String name) {
            this.proceededName = name;
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in these tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return namesIterator;
        }

        /** Allows the test to verify which name was passed to {@code proceed}. */
        String getProceededName() {
            return proceededName;
        }
    }

    /** Helper that tries to lock / unlock the {@code SecretKeys} utility via reflection. */
    private static void setSecretKeysLocked(boolean lock) throws Exception {
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");

        // First try a public static method named “lock” / “unlock”
        try {
            Method m = lock ? secretKeysClass.getMethod("lock") : secretKeysClass.getMethod("unlock");
            m.invoke(null);
            return;
        } catch (NoSuchMethodException ignored) {
            // continue – the class may expose a private field instead
        }

        // Fallback: look for a private static boolean field (commonly called “locked”)
        for (Field f : secretKeysClass.getDeclaredFields()) {
            if (f.getType() == boolean.class) {
                f.setAccessible(true);
                f.setBoolean(null, lock);
                return;
            }
        }

        // If we reach this point we could not change the lock state – tests that depend on
        // a locked state will be skipped.
        throw new IllegalStateException("Unable to change SecretKeys lock state via reflection");
    }

    /** Remember the original lock state so we can restore it after each test. */
    private boolean originalLockState;

    @Before
    public void captureOriginalLockState() throws Exception {
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
        try {
            Method isLocked = secretKeysClass.getMethod("isLocked");
            originalLockState = (boolean) isLocked.invoke(null);
        } catch (NoSuchMethodException e) {
            // If the method does not exist we assume the default is “unlocked”.
            originalLockState = false;
        }
    }

    @After
    public void restoreOriginalLockState() throws Exception {
        setSecretKeysLocked(originalLockState);
    }

    /* --------------------------------------------------------------
     *  Public method signatures of SecretKeysConfigSourceInterceptor
     * --------------------------------------------------------------
     *
     *   public SecretKeysConfigSourceInterceptor(Set<String> secrets)
     *   public ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *   public Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *
     */

    /** Basic functionality: when the secret‑key lock is *not* active the interceptor must simply
     *  delegate to the underlying context. */
    @Test
    public void getValue_allowedWhenUnlocked_returnsContextValue() throws Exception {
        // Ensure the lock is disabled
        setSecretKeysLocked(false);

        Set<String> secretNames = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        ConfigValue dummyValue = ConfigValue.builder()
                                            .withName("any.name")
                                            .withValue("dummy")
                                            .build();

        StubContext context = new StubContext(Collections.emptyIterator(), dummyValue);

        ConfigValue result = interceptor.getValue(context, "my.secret");

        assertSame("Interceptor should return the value produced by the context", dummyValue, result);
        assertEquals("Context.proceed should have been called with the original name",
                     "my.secret", context.getProceededName());
    }

    /** When the lock is active and the requested property is a declared secret, the interceptor
     *  must raise a {@link SecurityException} produced by {@link ConfigMessages#notAllowed(String)}. */
    @Test(expected = SecurityException.class)
    public void getValue_notAllowedWhenLockedAndSecret_throwsException() throws Exception {
        // Put the system into “locked” mode
        setSecretKeysLocked(true);

        Set<String> secretNames = new HashSet<>(Arrays.asList("top.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        StubContext context = new StubContext(Collections.emptyIterator(), null);

        // This call must throw SecurityException because “top.secret” is a secret and the lock is on.
        interceptor.getValue(context, "top.secret");
    }

    /** When the lock is active but the property name is *not* a secret, the interceptor must
     *  delegate normally. */
    @Test
    public void getValue_allowedWhenLockedButNotSecret_delegates() throws Exception {
        setSecretKeysLocked(true);

        Set<String> secretNames = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        ConfigValue dummy = ConfigValue.builder()
                                      .withName("regular.prop")
                                      .withValue("value")
                                      .build();

        StubContext context = new StubContext(Collections.emptyIterator(), dummy);

        ConfigValue result = interceptor.getValue(context, "regular.prop");

        assertSame(dummy, result);
        assertEquals("regular.prop", context.getProceededName());
    }

    /** When the lock is not active the iterator returned by the interceptor must be exactly the
     *  iterator supplied by the underlying context (no filtering). */
    @Test
    public void iterateNames_unlocked_returnsOriginalIterator() throws Exception {
        setSecretKeysLocked(false);

        Set<String> secretNames = new HashSet<>(Arrays.asList("s1"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        Iterator<String> original = Arrays.asList("a", "b", "s1").iterator();
        StubContext context = new StubContext(original, null);

        Iterator<String> result = interceptor.iterateNames(context);

        // Convert to a list for easy comparison
        assertThat("Iterator should contain all original elements when unlocked",
                   java.util.stream.StreamSupport.stream(
                           java.util.Spliterators.spliteratorUnknownSize(result, java.util.Spliterator.ORDERED),
                           false).toArray(String[]::new),
                   arrayContaining("a", "b", "s1"));
    }

    /** When the lock is active the interceptor must filter out any names that appear in the
     *  secret set. */
    @Test
    public void iterateNames_locked_filtersSecretNames() throws Exception {
        setSecretKeysLocked(true);

        Set<String> secretNames = new HashSet<>(Arrays.asList("secret1", "secret2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        Iterator<String> original = Arrays.asList("alpha", "secret1", "beta", "secret2", "gamma").iterator();
        StubContext context = new StubContext(original, null);

        Iterator<String> filtered = interceptor.iterateNames(context);

        // Collect the filtered names
        java.util.List<String> collected = new java.util.ArrayList<>();
        filtered.forEachRemaining(collected::add);

        assertThat("Filtered iterator must not contain secret names",
                   collected, not(hasItems("secret1", "secret2")));
        assertThat("Filtered iterator must contain the non‑secret names",
                   collected, containsInAnyOrder("alpha", "beta", "gamma"));
    }

    /** Edge case: an empty secret set must never cause a failure, regardless of the lock state. */
    @Test
    public void getValue_withEmptySecretSet_behavesNormally() throws Exception {
        setSecretKeysLocked(true);   // lock state should not matter because the set is empty

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());

        ConfigValue dummy = ConfigValue.builder()
                                      .withName("any")
                                      .withValue("val")
                                      .build();

        StubContext context = new StubContext(Collections.emptyIterator(), dummy);

        ConfigValue result = interceptor.getValue(context, "any");

        assertSame(dummy, result);
    }

    /** Edge case: the iterator supplied by the context may be empty – the interceptor must also
     *  return an empty iterator (both locked and unlocked). */
    @Test
    public void iterateNames_emptyUnderlyingIterator_returnsEmpty() throws Exception {
        setSecretKeysLocked(true);

        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(
                new HashSet<>(Collections.singletonList("secret")));

        StubContext context = new StubContext(Collections.emptyIterator(), null);

        Iterator<String> result = interceptor.iterateNames(context);
        assertFalse("Resulting iterator should have no elements", result.hasNext());
    }
}
