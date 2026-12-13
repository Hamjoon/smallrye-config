package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import sun.misc.Unsafe;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportProblem_7_STest {

    @Test
    public void testReportProblem() throws Exception {
        /* --------------------------------------------------------------------
         *  Create a ConfigMappingContext instance without invoking any constructor.
         *  The class does not expose a public or protected no‑arg constructor, so we
         *  use {@code Unsafe.allocateInstance} which creates an object without
         *  running its constructor.  This is safe for the purpose of this test
         *  because we only need the internal mutable state (the “problems” list)
         *  that is lazily initialised by the method under test.
         * -------------------------------------------------------------------- */
        Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
        unsafeField.setAccessible(true);
        Unsafe unsafe = (Unsafe) unsafeField.get(null);
        ConfigMappingContext context = (ConfigMappingContext) unsafe.allocateInstance(ConfigMappingContext.class);

        // --------------------------------------------------------------------
        //  Access the private 'problems' field that stores the collected problems.
        // --------------------------------------------------------------------
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> before = (List<Object>) problemsField.get(context);
        int beforeSize = before.size();

        // --------------------------------------------------------------------
        //  The exception we want to report.
        // --------------------------------------------------------------------
        RuntimeException toReport = new RuntimeException("my test problem");

        // --------------------------------------------------------------------
        //  Call the method under test.
        // --------------------------------------------------------------------
        Method reportProblem = ConfigMappingContext.class.getDeclaredMethod("reportProblem", Throwable.class);
        reportProblem.setAccessible(true);
        reportProblem.invoke(context, toReport);

        // --------------------------------------------------------------------
        //  Verify that a new problem has been added.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Object> after = (List<Object>) problemsField.get(context);
        assertEquals("A problem should have been added", beforeSize + 1, after.size());

        // --------------------------------------------------------------------
        //  The last element should correspond to the reported exception.
        //  The inner class ConfigValidationException$Problem exposes the message
        //  via a public getMessage() method.
        // --------------------------------------------------------------------
        Object problem = after.get(after.size() - 1);
        Method getMessage = problem.getClass().getMethod("getMessage");
        String message = (String) getMessage.invoke(problem);
        assertEquals("The stored problem message must match the exception message",
                "my test problem", message);
    }
}
