package io.smallrye.config;

import io.smallrye.config.SecretKeysConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config._private.ConfigMessages;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple stub implementation of {@link ConfigSourceInterceptorContext}. */
    private static class StubContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final List<String> names;
        private final List<String> proceededNames = new ArrayList<>();

        StubContext(ConfigValue valueToReturn, List<String> names) {
            this.valueToReturn = valueToReturn;
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            proceededNames.add(name);
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }

        List<String> getProceededNames() {
            return proceededNames;
        }
    }

    /** Helper to toggle the private static lock flag inside {@code SecretKeys}. */
    private static void setSecretKeysLocked(boolean locked) throws Exception {
        Class<?> secretKeysClass = Class.forName("io.smallrye.config.SecretKeys");
        // Find a static boolean field – the library uses a field called "locked" (or similar).
        // If the exact name is unknown we search for any static boolean field.
        for (Field f : secretKeysClass.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && f.getType() == boolean.class) {
                f.setAccessible(true);
                f.setBoolean(null, locked);
                return;
            }
        }
        throw new IllegalStateException("Unable to locate a static boolean lock field in SecretKeys");
    }

    @Before
    public void unlockSecretKeys() throws Exception {
        // Ensure a clean state before each test.
        setSecretKeysLocked(false);
    }

    @After
    public void unlockAfter() throws Exception {
        // Reset to unlocked after each test to avoid cross‑test interference.
        setSecretKeysLocked(false);
    }

    /* ---------------------------------------------------------------
     * Tests for getValue(...)
     * --------------------------------------------------------------- */

    @Test
    public void getValue_whenNotLocked_returnsProceededValue() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue expected = ConfigValue.builder()
                .withName("some.key")
                .withValue("theValue")
                .build();

        StubContext ctx = new StubContext(expected, Collections.emptyList());

        // Act
        ConfigValue actual = interceptor.getValue(ctx, "some.key");

        // Assert
        assertEquals("Returned ConfigValue must be the one supplied by the context",
                expected, actual);
        assertEquals("Context.proceed must have been called exactly once with the given name",
                Collections.singletonList("some.key"), ctx.getProceededNames());
    }

    @Test(expected = SecurityException.class)
    public void getValue_whenLockedAndNameIsSecret_throwsSecurityException() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        // lock the SecretKeys mechanism
        setSecretKeysLocked(true);

        ConfigValue dummy = ConfigValue.builder()
                .withName("my.secret")
                .withValue("shouldNotBeSeen")
                .build();

        StubContext ctx = new StubContext(dummy, Collections.emptyList());

        // Act – should throw SecurityException from ConfigMessages.msg.notAllowed(...)
        interceptor.getValue(ctx, "my.secret");
    }

    @Test
    public void getValue_whenLockedButNameIsNotSecret_delegatesToContext() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("my.secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        setSecretKeysLocked(true);

        ConfigValue expected = ConfigValue.builder()
                .withName("regular.key")
                .withValue("value")
                .build();

        StubContext ctx = new StubContext(expected, Collections.emptyList());

        // Act
        ConfigValue actual = interceptor.getValue(ctx, "regular.key");

        // Assert
        assertEquals(expected, actual);
        assertEquals(Collections.singletonList("regular.key"), ctx.getProceededNames());
    }

    /* ---------------------------------------------------------------
     * Tests for iterateNames(...)
     * --------------------------------------------------------------- */

    @Test
    public void iterateNames_whenNotLocked_returnsOriginalIterator() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        List<String> sourceNames = Arrays.asList("a", "secret", "b", "c");
        StubContext ctx = new StubContext(null, sourceNames);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Assert
        assertEquals(sourceNames, result);
    }

    @Test
    public void iterateNames_whenLocked_filtersOutSecretKeys() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("secret"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        setSecretKeysLocked(true);

        List<String> sourceNames = Arrays.asList("a", "secret", "b", "secret", "c");
        StubContext ctx = new StubContext(null, sourceNames);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Expected: all entries except the ones that are in the secret set
        List<String> expected = Arrays.asList("a", "b", "c");

        // Assert
        assertEquals(expected, result);
    }

    @Test
    public void iterateNames_whenLockedAndNoSecrets_returnsAllNames() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(); // empty secret set
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        setSecretKeysLocked(true);

        List<String> sourceNames = Arrays.asList("x", "y", "z");
        StubContext ctx = new StubContext(null, sourceNames);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> result = new ArrayList<>();
        it.forEachRemaining(result::add);

        // Assert – should be unchanged because there are no secrets to filter
        assertEquals(sourceNames, result);
    }

    @Test
    public void iterateNames_whenLockedAndAllNamesAreSecrets_returnsEmptyIterator() throws Exception {
        // Arrange
        Set<String> secretSet = new HashSet<>(Arrays.asList("s1", "s2"));
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        setSecretKeysLocked(true);

        List<String> sourceNames = Arrays.asList("s1", "s2");
        StubContext ctx = new StubContext(null, sourceNames);

        // Act
        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse("Iterator should have no elements", it.hasNext());
    }
}
