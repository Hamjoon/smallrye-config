package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

/**
 * Tests for {@link Expressions#isEnabled()}.
 *
 * The {@code Expressions} class determines its result from a static field {@code ENABLE}
 * whose {@code get()} method returns a {@link Boolean}.  The test manipulates this field
 * via reflection and a dynamic proxy to verify the three possible behaviours:
 *
 * <ul>
 *   <li>When {@code ENABLE} is {@code null} the method should return {@code true}.</li>
 *   <li>When {@code ENABLE.get()} returns {@code Boolean.TRUE} the method should return {@code true}.</li>
 *   <li>When {@code ENABLE.get()} returns {@code Boolean.FALSE} the method should return {@code false}.</li>
 * </ul>
 */
public class Expressions_isEnabled_1_SBTest {

    @Test
    public void testIsEnabled() throws Exception {
        // Obtain the static field that backs the isEnabled() logic.
        Field enableField = Expressions.class.getDeclaredField("ENABLE");
        enableField.setAccessible(true);

        // --------------------------------------------------------------------
        // 1. ENABLE == null  →  isEnabled() must return true (default)
        // --------------------------------------------------------------------
        enableField.set(null, null);
        assertTrue("When ENABLE is null, isEnabled() should be true", Expressions.isEnabled());

        // --------------------------------------------------------------------
        // 2. ENABLE.get() returns Boolean.TRUE  →  isEnabled() must return true
        // --------------------------------------------------------------------
        Object trueProxy = Proxy.newProxyInstance(
                enableField.getType().getClassLoader(),
                new Class<?>[]{enableField.getType()},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("get".equals(method.getName())) {
                            return Boolean.TRUE;
                        }
                        // For any other method (e.g., toString), fall back to default behaviour
                        return method.invoke(this, args);
                    }
                });
        enableField.set(null, trueProxy);
        assertTrue("When ENABLE.get() returns true, isEnabled() should be true", Expressions.isEnabled());

        // --------------------------------------------------------------------
        // 3. ENABLE.get() returns Boolean.FALSE  →  isEnabled() must return false
        // --------------------------------------------------------------------
        Object falseProxy = Proxy.newProxyInstance(
                enableField.getType().getClassLoader(),
                new Class<?>[]{enableField.getType()},
                new InvocationHandler() {
                    @Override
                    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
                        if ("get".equals(method.getName())) {
                            return Boolean.FALSE;
                        }
                        return method.invoke(this, args);
                    }
                });
        enableField.set(null, falseProxy);
        assertFalse("When ENABLE.get() returns false, isEnabled() should be false", Expressions.isEnabled());
    }
}
