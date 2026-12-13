package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingContext_reportProblem_7_STest {

    @Test
    public void testReportProblem() throws Exception {
        // Create an instance of ConfigMappingContext using a no‑arg constructor (made accessible if necessary)
        Constructor<ConfigMappingContext> ctor = ConfigMappingContext.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingContext context = ctor.newInstance();

        // Access the private 'problems' field that stores the collected problems
        Field problemsField = ConfigMappingContext.class.getDeclaredField("problems");
        problemsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> before = (List<Object>) problemsField.get(context);
        int beforeSize = before.size();

        // The exception we want to report
        RuntimeException toReport = new RuntimeException("my test problem");

        // Call the method under test
        context.reportProblem(toReport);

        // Verify that a new problem has been added
        @SuppressWarnings("unchecked")
        List<Object> after = (List<Object>) problemsField.get(context);
        assertEquals("A problem should have been added", beforeSize + 1, after.size());

        // The last element should correspond to the reported exception
        Object problem = after.get(after.size() - 1);
        // The Problem class (inner class of ConfigValidationException) exposes the message via getMessage()
        Method getMessage = problem.getClass().getMethod("getMessage");
        String message = (String) getMessage.invoke(problem);
        assertEquals("The stored problem message must match the exception message",
                "my test problem", message);
    }
}
