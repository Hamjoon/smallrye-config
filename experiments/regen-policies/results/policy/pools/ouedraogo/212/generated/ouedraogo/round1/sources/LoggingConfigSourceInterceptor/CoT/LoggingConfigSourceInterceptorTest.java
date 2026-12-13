package io.smallrye.config;

import io.smallrye.config.LoggingConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.Iterator;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class LoggingConfigSourceInterceptorTest {

    /*** Helper context that can be programmed for different behaviours ***/
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final String nameToReturn;
        private final ConfigValue valueToReturn;
        private final RuntimeException exceptionToThrow;
        private int callCount = 0; // counts how many times proceed() has been invoked

        /**
         * Normal context – simply returns the supplied ConfigValue (may be null) each time.
         */
        TestContext(ConfigValue valueToReturn) {
            this(valueToReturn, null);
        }

        /**
         * Context that throws an exception the first time {@code proceed} is called,
         * then returns the supplied ConfigValue on subsequent calls.
         *
         * @param exceptionToThrow the exception that will be thrown on the first call
         * @param valueToReturn    the value to return after the exception
         */
        TestContext(RuntimeException exceptionToThrow, ConfigValue valueToReturn) {
            this(null, valueToReturn, exceptionToThrow);
        }

        private TestContext(String nameToReturn, ConfigValue valueToReturn, RuntimeException exceptionToThrow) {
            this.nameToReturn = nameToReturn;
            this.valueToReturn = valueToReturn;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        public ConfigValue proceed(String name) {
            callCount++;
            if (exceptionToThrow != null && callCount == 1) {
                throw exceptionToThrow;
            }
            // If a specific name is pre‑programmed, use it; otherwise forward the given name.
            String effectiveName = (nameToReturn != null) ? nameToReturn : name;
            if (valueToReturn == null) {
                return null;
            }
            // Return a *new* ConfigValue each call so that callers cannot rely on reference identity.
            return ConfigValue.builder()
                    .withName(effectiveName)
                    .withValue(valueToReturn.getValue())
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used by the interceptor – simple delegation to proceed().
            return proceed(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not required for these tests.
            return new Iterator<String>() {
                private boolean done = false;

                @Override
                public boolean hasNext() {
                    return !done;
                }

                @Override
                public String next() {
                    if (done) {
                        throw new NoSuchElementException();
                    }
                    done = true;
                    return "unused";
                }
            };
        }

        public int getCallCount() {
            return callCount;
        }
    }

    /*** 1. Verify that when the interceptor is disabled it simply forwards the call ***/
    @Test
    public void testDisabledInterceptorForwardsCall() {
        ConfigValue expected = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .build();

        TestContext ctx = new TestContext(expected);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false); // disabled

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertEquals("Returned ConfigValue must be the one supplied by the context", expected, result);
        assertEquals("Context.proceed should be invoked exactly once", 1, ctx.getCallCount());
    }

    /*** 2. When enabled and a non‑null value is returned, the interceptor returns it ***/
    @Test
    public void testEnabledInterceptorReturnsFoundValue() {
        ConfigValue sourceValue = ConfigValue.builder()
                .withName("found.key")
                .withValue("foundValue")
                .build();

        TestContext ctx = new TestContext(sourceValue);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true); // enabled

        ConfigValue result = interceptor.getValue(ctx, "found.key");
        assertNotNull("Result must not be null when context supplies a value", result);
        assertEquals("Returned value must match the one supplied by the context", sourceValue.getValue(), result.getValue());
        assertEquals("Returned name must match the one supplied by the context", sourceValue.getName(), result.getName());
        assertEquals("Context.proceed should be called exactly once in the unlocked path", 1, ctx.getCallCount());
    }

    /*** 3. When enabled but the context returns null, the interceptor also returns null ***/
    @Test
    public void testEnabledInterceptorReturnsNullWhenNotFound() {
        TestContext ctx = new TestContext((ConfigValue) null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "missing.key");
        assertNull("Result must be null when the underlying context returns null", result);
        assertEquals("Context.proceed should be called exactly once", 1, ctx.getCallCount());
    }

    /*** 4. Simulate a SecurityException thrown inside the unlocked (doLocked) block.
         The interceptor must catch it and then retry the lookup in the “locked” branch. ***/
    @Test
    public void testSecurityExceptionFallsBackToLockedPath() {
        ConfigValue secretValue = ConfigValue.builder()
                .withName("secret.key")
                .withValue("secretValue")
                .build();

        // First call throws SecurityException, second call returns the secret value.
        TestContext ctx = new TestContext(new SecurityException("simulated lock failure"), secretValue);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "secret.key");
        assertNotNull("Result must be the secret value after fallback", result);
        assertEquals("Returned value must be the secret value", secretValue.getValue(), result.getValue());
        assertEquals("Two calls to proceed are expected – one failed, one succeeded", 2, ctx.getCallCount());
    }

    /*** 5. When the locked path also yields null, the interceptor must return null ***/
    @Test
    public void testSecurityExceptionWithNullInLockedPath() {
        // First call throws, second call returns null.
        TestContext ctx = new TestContext(new SecurityException("lock failure"), null);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(true);

        ConfigValue result = interceptor.getValue(ctx, "absent.secret");
        assertNull("Result must be null when both unlocked and locked look‑ups return null", result);
        assertEquals("Two calls to proceed are expected", 2, ctx.getCallCount());
    }

    /*** 6. Edge case – passing a null property name. The interceptor should simply forward the call. ***/
    @Test
    public void testNullPropertyNameIsHandledGracefully() {
        ConfigValue value = ConfigValue.builder()
                .withName(null) // name may be null in this artificial test
                .withValue("nullNameValue")
                .build();

        TestContext ctx = new TestContext(value);
        LoggingConfigSourceInterceptor interceptor = new LoggingConfigSourceInterceptor(false); // disabled – bypasses logging checks

        ConfigValue result = interceptor.getValue(ctx, null);
        assertNotNull("Result must not be null even when the property name is null", result);
        assertEquals("Value must match the one supplied by the context", "nullNameValue", result.getValue());
        assertEquals("Call count must be one", 1, ctx.getCallCount());
    }
}
