package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /**
     * Simple in‑memory logger that records which methods were called.
     */
    private static class TestLogger implements ConfigLogging {
        private boolean debugEnabled;
        private String lastLookupName;
        private String lastLookupSource;
        private String lastLookupValue;
        private String lastNotFoundName;
        private int lookupCalls;
        private int notFoundCalls;

        TestLogger(boolean debugEnabled) {
            this.debugEnabled = debugEnabled;
        }

        // ----- ConfigLogging API -------------------------------------------------
        @Override
        public void failedToRetrieveClassloader(Throwable cause) {
            // not needed for this test
        }

        @Override
        public void lookup(String name, String source, String value) {
            this.lastLookupName = name;
            this.lastLookupSource = source;
            this.lastLookupValue = value;
            this.lookupCalls++;
        }

        @Override
        public void notFound(String name) {
            this.lastNotFoundName = name;
            this.notFoundCalls++;
        }

        @Override
        public void failedToRetrieveDeclaredConstructor(Throwable cause, String clazz, String paramTypes) {
            // not needed for this test
        }

        @Override
        public void failedToSetAccessible(Throwable cause, String accessibleObject) {
            // not needed for this test
        }

        @Override
        public void configLocationsNotFound(String name, String value) {
            // not needed for this test
        }

        @Override
        public void loadedConfigSource(String name, int ordinal) {
            // not needed for this test
        }

        // ----- BasicLogger (via inheritance) ------------------------------------
        @Override
        public boolean isDebugEnabled() {
            return debugEnabled;
        }

        // The remaining methods of BasicLogger are not required for the tests
        // and can be left with empty bodies.
        @Override public void debug(String s) {}
        @Override public void debug(String s, Object... objects) {}
        @Override public void info(String s) {}
        @Override public void info(String s, Object... objects) {}
        @Override public void warn(String s) {}
        @Override public void warn(String s, Object... objects) {}
        @Override public void error(String s) {}
        @Override public void error(String s, Object... objects) {}
        @Override public void trace(String s) {}
        @Override public void trace(String s, Object... objects) {}
        @Override public void fatal(String s) {}
        @Override public void fatal(String s, Object... objects) {}
    }

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation that can
     * return a predefined sequence of results (either {@link ConfigValue} or
     * {@link RuntimeException}).
     */
    private static class SequenceContext implements ConfigSourceInterceptorContext {
        private final List<Object> sequence;
        private int index = 0;

        SequenceContext(Object... sequence) {
            this.sequence = Arrays.asList(sequence);
        }

        @Override
        public ConfigValue proceed(String name) {
            if (index >= sequence.size()) {
                throw new IllegalStateException("No more elements in the sequence");
            }
            Object o = sequence.get(index++);
            if (o instanceof RuntimeException) {
                throw (RuntimeException) o;
            }
            return (ConfigValue) o;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not needed for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    private TestLogger originalLogger; // keep reference to restore after tests

    /**
     * Replace the static {@code ConfigLogging.log} field with a mutable test logger.
     */
    @Before
    public void setUp() throws Exception {
        // Capture the original logger to restore later.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        originalLogger = (TestLogger) logField.get(null);
    }

    @After
    public void tearDown() throws Exception {
        // Restore the original logger (if any) to avoid side effects.
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        logField.set(null, originalLogger);
    }

    /**
     * Helper that installs a {@link TestLogger} with the requested debug flag.
     */
    private TestLogger installTestLogger(boolean debugEnabled) throws Exception {
        TestLogger testLogger = new TestLogger(debugEnabled);
        Field logField = ConfigLogging.class.getDeclaredField("log");
        logField.setAccessible(true);
        // Remove the final modifier (works on most JVMs for test purposes)
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(logField, logField.getModifiers() & ~java.lang.reflect.Modifier.FINAL);
        logField.set(null, testLogger);
        return testLogger;
    }

    @Test
    public void testDisabledInterceptorShouldSimplyProceed() throws Exception {
        TestLogger logger = installTestLogger(true); // debug flag irrelevant when disabled

        ConfigValue expected = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .build();

        ConfigSourceInterceptorContext ctx = new SequenceContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertEquals("Returned ConfigValue must be the one supplied by the context", expected, result);
        assertEquals("No lookup should have been performed when interceptor is disabled", 0, logger.lookupCalls);
        assertEquals("No notFound should have been performed when interceptor is disabled", 0, logger.notFoundCalls);
    }

    @Test
    public void testEnabledDebugTrueValueFound() throws Exception {
        TestLogger logger = installTestLogger(true);

        ConfigValue supplied = ConfigValue.builder()
                .withName("found.key")
                .withValue("foundValue")
                .build();

        ConfigSourceInterceptorContext ctx = new SequenceContext(supplied);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "found.key");
        assertEquals(supplied, result);
        assertEquals(1, logger.lookupCalls);
        assertEquals("found.key", logger.lastLookupName);
        // The source location comes from ConfigValue#getLocation()
        assertEquals(supplied.getLocation(), logger.lastLookupSource);
        assertEquals(supplied.getValue(), logger.lastLookupValue);
        assertEquals(0, logger.notFoundCalls);
    }

    @Test
    public void testEnabledDebugTrueValueNotFound() throws Exception {
        TestLogger logger = installTestLogger(true);

        ConfigSourceInterceptorContext ctx = new SequenceContext((ConfigValue) null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull("When the underlying context returns null, the interceptor must also return null", result);
        assertEquals(0, logger.lookupCalls);
        assertEquals(1, logger.notFoundCalls);
        assertEquals("missing.key", logger.lastNotFoundName);
    }

    @Test
    public void testSecretKeyIsHandledWithoutLoggingActualValue() throws Exception {
        TestLogger logger = installTestLogger(true);

        ConfigValue secretResult = ConfigValue.builder()
                .withName("secret.key")
                .withValue("realSecret")
                .build();

        // First call throws SecurityException, second call returns the secret ConfigValue
        ConfigSourceInterceptorContext ctx = new SequenceContext(
                new SecurityException("access denied"),
                secretResult
        );

        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "secret.key");
        assertEquals(secretResult, result);
        assertEquals(1, logger.lookupCalls);
        assertEquals("secret.key", logger.lastLookupName);
        assertEquals("secret", logger.lastLookupSource);
        assertEquals("secret", logger.lastLookupValue);
        assertEquals(0, logger.notFoundCalls);
    }

    @Test
    public void testEnabledFalseDebugFlagIgnored() throws Exception {
        // Debug flag true but interceptor disabled – logging must not happen.
        TestLogger logger = installTestLogger(true);

        ConfigValue supplied = ConfigValue.builder()
                .withName("any.key")
                .withValue("anyValue")
                .build();

        ConfigSourceInterceptorContext ctx = new SequenceContext(supplied);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false);

        ConfigValue result = interceptor.getValue(ctx, "any.key");
        assertEquals(supplied, result);
        assertEquals(0, logger.lookupCalls);
        assertEquals(0, logger.notFoundCalls);
    }

    @Test
    public void testEnabledTrueDebugFalseLoggingSkipped() throws Exception {
        // Debug disabled – the interceptor must bypass all logging.
        TestLogger logger = installTestLogger(false);

        ConfigValue supplied = ConfigValue.builder()
                .withName("no.debug.key")
                .withValue("noDebugValue")
                .build();

        ConfigSourceInterceptorContext ctx = new SequenceContext(supplied);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "no.debug.key");
        assertEquals(supplied, result);
        assertEquals(0, logger.lookupCalls);
        assertEquals(0, logger.notFoundCalls);
    }
}
