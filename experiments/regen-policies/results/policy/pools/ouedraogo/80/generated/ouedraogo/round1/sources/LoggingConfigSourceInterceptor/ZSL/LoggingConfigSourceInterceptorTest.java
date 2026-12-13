package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.security.PrivilegedActionException;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /** Simple proxy based logger that records calls to {@code lookup} and {@code notFound}. */
    private static class RecordingLogger implements java.lang.reflect.InvocationHandler {
        boolean debugEnabled = true;
        String lastLookupName;
        String lastLookupSource;
        String lastLookupValue;
        String lastNotFoundName;

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) throws Throwable {
            String m = method.getName();
            if ("isDebugEnabled".equals(m)) {
                return debugEnabled;
            } else if ("lookup".equals(m) && args != null && args.length == 3) {
                lastLookupName = (String) args[0];
                lastLookupSource = (String) args[1];
                lastLookupValue = (String) args[2];
                return null;
            } else if ("notFound".equals(m) && args != null && args.length == 1) {
                lastNotFoundName = (String) args[0];
                return null;
            }
            // All other methods (debug, info, etc.) are no‑ops.
            return null;
        }

        void reset() {
            lastLookupName = null;
            lastLookupSource = null;
            lastLookupValue = null;
            lastNotFoundName = null;
        }
    }

    /** Minimal implementation of {@link ConfigSourceInterceptorContext} used by the tests. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final Deque<Action> actions = new ArrayDeque<>();

        /** Represents what the next call to {@code proceed} should do. */
        private static abstract class Action {
            abstract ConfigValue apply(String name) throws SecurityException;
        }

        private static class ReturnValue extends Action {
            private final ConfigValue value;
            ReturnValue(ConfigValue value) { this.value = value; }
            @Override ConfigValue apply(String name) { return value; }
        }

        private static class ThrowException extends Action {
            private final RuntimeException exception;
            ThrowException(RuntimeException exception) { this.exception = exception; }
            @Override ConfigValue apply(String name) { throw exception; }
        }

        /** Queue an action that returns the supplied {@code value}. */
        TestContext thenReturn(ConfigValue value) {
            actions.addLast(new ReturnValue(value));
            return this;
        }

        /** Queue an action that throws the supplied {@code exception}. */
        TestContext thenThrow(RuntimeException exception) {
            actions.addLast(new ThrowException(exception));
            return this;
        }

        @Override
        public ConfigValue proceed(String name) {
            Action a = actions.pollFirst();
            if (a == null) {
                throw new IllegalStateException("No more actions defined for name: " + name);
            }
            return a.apply(name);
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in these tests");
        }

        @Override
        public java.util.Iterator<String> iterateNames() {
            throw new UnsupportedOperationException("iterateNames not used in these tests");
        }
    }

    private ConfigLogging originalLogger;
    private RecordingLogger loggerHandler;
    private ConfigLogging proxyLogger;

    @Before
    public void setUp() throws Exception {
        // Save original logger so we can restore it later.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (ConfigLogging) logField.get(null);

        // Create a proxy logger that records calls.
        loggerHandler = new RecordingLogger();
        proxyLogger = (ConfigLogging) java.lang.reflect.Proxy.newProxyInstance(
                ConfigLogging.class.getClassLoader(),
                new Class[]{ConfigLogging.class},
                loggerHandler);

        // Replace the static final logger with our proxy (using reflection to break final).
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, proxyLogger);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~Modifier.FINAL);
        logField.set(null, originalLogger);
    }

    private ConfigValue buildValue(String name, String value, String source) {
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withConfigSourceName(source)
                .withConfigSourceOrdinal(100);
        // The builder API of SmallRye returns a ConfigValue directly via build().
        // Since the real method name is not public in the stub, we use reflection to invoke it.
        try {
            java.lang.reflect.Method buildMethod = builder.getClass().getMethod("build");
            return (ConfigValue) buildMethod.invoke(builder);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testGetValueWhenInterceptorDisabled() {
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);
        ConfigValue expected = buildValue("my.prop", "myValue", "mySource");
        TestContext ctx = new TestContext().thenReturn(expected);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");
        assertSame("When disabled, interceptor must return the value from context directly", expected, result);
        assertNull("Logger must not receive a lookup call when disabled", loggerHandler.lastLookupName);
        assertNull("Logger must not receive a notFound call when disabled", loggerHandler.lastNotFoundName);
    }

    @Test
    public void testGetValueWhenDebugDisabled() throws Exception {
        // Force logger to report debug disabled.
        loggerHandler.debugEnabled = false;

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = buildValue("prop", "val", "src");
        TestContext ctx = new TestContext().thenReturn(expected);

        ConfigValue result = interceptor.getValue(ctx, "prop");
        assertSame(expected, result);
        assertNull(loggerHandler.lastLookupName);
        assertNull(loggerHandler.lastNotFoundName);
    }

    @Test
    public void testLookupFound() {
        loggerHandler.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue expected = buildValue("found.prop", "foundVal", "foundSrc");
        TestContext ctx = new TestContext().thenReturn(expected);

        ConfigValue result = interceptor.getValue(ctx, "found.prop");
        assertSame(expected, result);
        assertEquals("found.prop", loggerHandler.lastLookupName);
        assertEquals("foundSrc", loggerHandler.lastLookupSource);
        assertEquals("foundVal", loggerHandler.lastLookupValue);
        assertNull(loggerHandler.lastNotFoundName);
    }

    @Test
    public void testLookupNotFound() {
        loggerHandler.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        TestContext ctx = new TestContext().thenReturn(null);

        ConfigValue result = interceptor.getValue(ctx, "missing.prop");
        assertNull(result);
        assertNull(loggerHandler.lastLookupName);
        assertEquals("missing.prop", loggerHandler.lastNotFoundName);
    }

    @Test
    public void testSecretKeySuccessfulLookup() {
        loggerHandler.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        ConfigValue secret = buildValue("secret.key", "realSecret", "secretSrc");
        TestContext ctx = new TestContext()
                .thenThrow(new SecurityException("locked"))
                .thenReturn(secret);

        ConfigValue result = interceptor.getValue(ctx, "secret.key");
        assertSame(secret, result);
        // The secret path must log using the placeholder "secret"/"secret".
        assertEquals("secret.key", loggerHandler.lastLookupName);
        assertEquals("secret", loggerHandler.lastLookupSource);
        assertEquals("secret", loggerHandler.lastLookupValue);
        assertNull(loggerHandler.lastNotFoundName);
    }

    @Test
    public void testSecretKeyNotFound() {
        loggerHandler.debugEnabled = true;
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);
        TestContext ctx = new TestContext()
                .thenThrow(new SecurityException("locked"))
                .thenReturn(null);

        ConfigValue result = interceptor.getValue(ctx, "secret.missing");
        assertNull(result);
        assertNull(loggerHandler.lastLookupName);
        assertEquals("secret.missing", loggerHandler.lastNotFoundName);
    }
}
