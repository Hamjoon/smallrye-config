package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple concrete implementation of {@link ConfigSourceInterceptorContext} used for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final Iterator<String> nameIterator;

        SimpleContext(ConfigValue valueToReturn, Iterator<String> nameIterator) {
            this.valueToReturn = valueToReturn;
            this.nameIterator = nameIterator;
        }

        @Override
        public ConfigValue proceed(String name) {
            // In a real implementation the name would be used to locate the value.
            // For the purposes of these tests we simply return the preset value.
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Helper to toggle the internal lock flag of {@link SecretKeys}. */
    private void setSecretKeysLocked(boolean locked) throws Exception {
        // The actual field name is not part of the public API.  We try the most common
        // candidates via reflection.  If none are present the test will fail early,
        // signalling that the library version under test has changed.
        Class<?> clazz = Class.forName("io.smallrye.config.SecretKeys");
        Field field = null;
        try {
            field = clazz.getDeclaredField("locked");
        } catch (NoSuchFieldException e) {
            // try an alternative name
            field = clazz.getDeclaredField("LOCKED");
        }
        field.setAccessible(true);
        field.setBoolean(null, locked);
    }

    /** Ensure the lock is cleared before each test. */
    @Before
    public void resetLock() throws Exception {
        setSecretKeysLocked(false);
    }

    /** Ensure the lock is cleared after each test (good hygiene). */
    @After
    public void clearLock() throws Exception {
        setSecretKeysLocked(false);
    }

    @Test
    public void testGetValueWhenUnlockedProceeds() throws Exception {
        // arrange
        Set<String> secretNames = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        ConfigValue expected = ConfigValue.builder()
                .withName("some.key")
                .withValue("someValue")
                .build();

        SimpleContext context = new SimpleContext(expected, Collections.emptyIterator());

        // act
        ConfigValue actual = interceptor.getValue(context, "some.key");

        // assert
        assertSame("When unlocked the interceptor must return the value from the context unchanged",
                expected, actual);
    }

    @Test
    public void testGetValueWhenLockedAndSecretThrows() throws Exception {
        // arrange
        Set<String> secretNames = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        setSecretKeysLocked(true);

        ConfigValue dummy = ConfigValue.builder()
                .withName("secret.key")
                .withValue("value")
                .build();

        SimpleContext context = new SimpleContext(dummy, Collections.emptyIterator());

        // act / assert
        try {
            interceptor.getValue(context, "secret.key");
            fail("Expected a SecurityException because the key is a locked secret");
        } catch (SecurityException expected) {
            // The message should contain the name of the secret as produced by ConfigMessages
            assertTrue(expected.getMessage().contains("secret.key"));
        }
    }

    @Test
    public void testGetValueWhenLockedAndNotSecretProceeds() throws Exception {
        // arrange
        Set<String> secretNames = new HashSet<>(Arrays.asList("secret.key"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        setSecretKeysLocked(true);

        ConfigValue expected = ConfigValue.builder()
                .withName("normal.key")
                .withValue("normalValue")
                .build();

        SimpleContext context = new SimpleContext(expected, Collections.emptyIterator());

        // act
        ConfigValue actual = interceptor.getValue(context, "normal.key");

        // assert
        assertSame("Non‑secret keys must be allowed even when the secret lock is active",
                expected, actual);
    }

    @Test
    public void testIterateNamesWhenUnlockedReturnsOriginalIterator() throws Exception {
        // arrange
        Set<String> secretNames = new HashSet<>(Arrays.asList("secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);

        List<String> originalNames = Arrays.asList("a", "b", "c");
        SimpleContext context = new SimpleContext(null, originalNames.iterator());

        // act
        Iterator<String> resultIter = interceptor.iterateNames(context);

        // assert – the iterator should produce the same sequence
        List<String> collected = new ArrayList<>();
        resultIter.forEachRemaining(collected::add);
        assertEquals("When unlocked the iterator must be unchanged", originalNames, collected);
    }

    @Test
    public void testIterateNamesWhenLockedFiltersSecrets() throws Exception {
        // arrange
        Set<String> secretNames = new HashSet<>(Arrays.asList("secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        setSecretKeysLocked(true);

        List<String> allNames = Arrays.asList("alpha", "secret", "beta", "secret", "gamma");
        SimpleContext context = new SimpleContext(null, allNames.iterator());

        // act
        Iterator<String> resultIter = interceptor.iterateNames(context);

        // assert – the returned iterator must not contain any secret entries
        List<String> filtered = new ArrayList<>();
        resultIter.forEachRemaining(filtered::add);
        List<String> expected = Arrays.asList("alpha", "beta", "gamma");
        assertEquals("Secret names must be removed when the lock is active", expected, filtered);
    }

    @Test
    public void testIterateNamesWhenLockedWithNoSecretsReturnsAll() throws Exception {
        // arrange
        Set<String> secretNames = Collections.emptySet();
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretNames);
        setSecretKeysLocked(true);

        List<String> allNames = Arrays.asList("one", "two", "three");
        SimpleContext context = new SimpleContext(null, allNames.iterator());

        // act
        Iterator<String> resultIter = interceptor.iterateNames(context);

        // assert – without any secret entries the iterator should be untouched
        List<String> collected = new ArrayList<>();
        resultIter.forEachRemaining(collected::add);
        assertEquals(allNames, collected);
    }
}
