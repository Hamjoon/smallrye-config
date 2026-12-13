package io.smallrye.config;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.*;

public class SecretKeysConfigSourceInterceptorTest {

    /** Simple concrete implementation of {@link ConfigSourceInterceptorContext}
     *  used only for the purpose of these unit‑tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Set<String> names;

        SimpleContext(Set<String> names) {
            this.names = names;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return a ConfigValue whose name/value are easy to recognise.
            return ConfigValue.builder()
                    .withName(name)
                    .withValue("value-of-" + name)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the tests – delegate to proceed.
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return names.iterator();
        }
    }

    /** Helper to (temporarily) flip the lock state of {@link SecretKeys}. */
    private static class SecretKeysLock implements AutoCloseable {
        private final boolean previous;

        SecretKeysLock(boolean lock) throws Exception {
            Field f = SecretKeys.class.getDeclaredField("locked");
            f.setAccessible(true);
            this.previous = (boolean) f.get(null);
            f.setBoolean(null, lock);
        }

        @Override
        public void close() throws Exception {
            Field f = SecretKeys.class.getDeclaredField("locked");
            f.setAccessible(true);
            f.setBoolean(null, previous);
        }
    }

    private Set<String> secretSet;
    private ConfigSourceInterceptorContext context;

    @Before
    public void setUp() {
        secretSet = new HashSet<>();
        // a default context that contains a few names – the exact content is not
        // important for the basic “unlocked” tests.
        context = new SimpleContext(new HashSet<>(Set.of("alpha", "beta", "gamma")));
    }

    @After
    public void tearDown() throws Exception {
        // Ensure the lock is cleared after every test – safety net in case a test
        // leaves it in a locked state.
        try (SecretKeysLock ignored = new SecretKeysLock(false)) {
            // nothing – just resetting.
        }
    }

    // ---------------------------------------------------------------------
    //  Public method signatures extracted from SecretKeysConfigSourceInterceptor
    // ---------------------------------------------------------------------
    // 1. SecretKeysConfigSourceInterceptor(Set<String> secrets)
    // 2. ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // 3. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)

    // ---------------------------------------------------------------------
    //  Basic functionality tests
    // ---------------------------------------------------------------------

    @Test
    public void constructorShouldAcceptEmptySecretSet() {
        new SecretKeysConfigSourceInterceptor(Collections.emptySet());
        // No exception = success
    }

    @Test
    public void getValue_ShouldDelegateWhenNotLocked() {
        secretSet.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        ConfigValue result = interceptor.getValue(context, "any.key");

        assertNotNull(result);
        assertEquals("any.key", result.getName());
        assertEquals("value-of-any.key", result.getValue());
    }

    @Test
    public void getValue_ShouldDelegateWhenLockedButNameIsNotSecret() throws Exception {
        secretSet.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        try (SecretKeysLock ignored = new SecretKeysLock(true)) {
            ConfigValue result = interceptor.getValue(context, "regular.key");
            assertNotNull(result);
            assertEquals("regular.key", result.getName());
            assertEquals("value-of-regular.key", result.getValue());
        }
    }

    @Test(expected = SecurityException.class)
    public void getValue_ShouldThrowWhenLockedAndNameIsSecret() throws Exception {
        secretSet.add("my.secret");
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        try (SecretKeysLock ignored = new SecretKeysLock(true)) {
            interceptor.getValue(context, "my.secret");
        }
    }

    @Test
    public void iterateNames_ShouldReturnAllWhenNotLocked() {
        Set<String> names = new HashSet<>(Set.of("one", "two", "three"));
        ConfigSourceInterceptorContext localCtx = new SimpleContext(names);
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        Iterator<String> it = interceptor.iterateNames(localCtx);
        Set<String> result = new HashSet<>();
        it.forEachRemaining(result::add);

        assertEquals(names, result);
    }

    @Test
    public void iterateNames_ShouldFilterSecretNamesWhenLocked() throws Exception {
        secretSet.add("secret.one");
        secretSet.add("secret.three");
        Set<String> names = new HashSet<>(Set.of("secret.one", "regular.two", "secret.three", "regular.four"));
        ConfigSourceInterceptorContext localCtx = new SimpleContext(names);
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);

        try (SecretKeysLock ignored = new SecretKeysLock(true)) {
            Iterator<String> it = interceptor.iterateNames(localCtx);
            Set<String> result = new HashSet<>();
            it.forEachRemaining(result::add);

            // Only the non‑secret names must survive
            Set<String> expected = Set.of("regular.two", "regular.four");
            assertEquals(expected, result);
        }
    }

    // ---------------------------------------------------------------------
    //  Edge‑case / exceptional scenarios
    // ---------------------------------------------------------------------

    @Test
    public void getValue_ShouldAllowNullValueFromContextWhenNotLocked() {
        // Context that returns null ConfigValue – this is legal for the interceptor
        ConfigSourceInterceptorContext nullReturningCtx = new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { return null; }
            @Override public ConfigValue restart(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(Collections.emptySet());

        ConfigValue result = interceptor.getValue(nullReturningCtx, "any");
        assertNull(result);
    }

    @Test
    public void iterateNames_ShouldHandleEmptyUnderlyingIteratorWhenLocked() throws Exception {
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        ConfigSourceInterceptorContext emptyCtx = new SimpleContext(Collections.emptySet());

        try (SecretKeysLock ignored = new SecretKeysLock(true)) {
            Iterator<String> it = interceptor.iterateNames(emptyCtx);
            assertFalse(it.hasNext());
        }
    }

    @Test
    public void constructor_ShouldHandleNullSetGracefully() {
        // The class does not guard against null – passing null will cause NPE later.
        // The test verifies that the constructor itself does not throw.
        new SecretKeysConfigSourceInterceptor(null);
        // No exception here; subsequent calls will NPE, which is expected behaviour.
    }

    @Test(expected = NullPointerException.class)
    public void getValue_ShouldThrowNPEWhenContextIsNull() {
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        interceptor.getValue(null, "any");
    }

    @Test(expected = NullPointerException.class)
    public void iterateNames_ShouldThrowNPEWhenContextIsNull() {
        SecretKeysConfigSourceInterceptor interceptor = new SecretKeysConfigSourceInterceptor(secretSet);
        interceptor.iterateNames(null);
    }
}
