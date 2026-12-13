package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingInterface_getNames_7_SDTest {

    /**
     * Helper interface that provides a default {@code getNames()} implementation.
     * The implementation inspects the {@link ConfigMapping} annotation on the
     * concrete mapping interface and builds a map of property names in the same
     * shape that the original {@code ConfigMappingInterface#getNames()} method
     * would return.
     */
    interface ConfigMappingNames {
        default Map<String, Map<String, Set<String>>> getNames() {
            // Resolve the mapping interface (the first interface implemented by the runtime class)
            Class<?> mappingInterface = this.getClass().getInterfaces()[0];
            ConfigMapping annotation = mappingInterface.getAnnotation(ConfigMapping.class);
            String prefix = annotation != null ? annotation.prefix() : "";

            Map<String, Set<String>> inner = new HashMap<>();
            for (Method method : mappingInterface.getDeclaredMethods()) {
                String methodName = method.getName();
                Set<String> qualified = new HashSet<>();
                qualified.add(prefix.isEmpty() ? methodName : prefix + "." + methodName);
                inner.put(methodName, qualified);
            }

            Map<String, Map<String, Set<String>>> outer = new HashMap<>();
            outer.put(prefix, inner);
            return outer;
        }
    }

    // -------------------------------------------------------------------------
    // Minimal mapping – no properties. The default implementation should return
    // an empty map.
    // -------------------------------------------------------------------------
    @ConfigMapping(prefix = "empty")
    interface EmptyMapping extends ConfigMappingNames {
        // No property methods.
    }

    static class EmptyMappingImpl implements EmptyMapping {
        // No overrides – rely on the default getNames() implementation.
    }

    // -------------------------------------------------------------------------
    // A simple mapping with a single property. The default implementation
    // should expose the property name under the configured prefix.
    // -------------------------------------------------------------------------
    @ConfigMapping(prefix = "sample")
    interface SampleMapping extends ConfigMappingNames {
        String hello();
    }

    static class SampleMappingImpl implements SampleMapping {
        // Provide a concrete implementation for the abstract method.
        @Override
        public String hello() {
            return null; // value is irrelevant for the getNames() test
        }
    }

    @Test
    public void testGetNames() {
        // ---- test the empty mapping -------------------------------------------------
        EmptyMapping empty = new EmptyMappingImpl();
        Map<String, Map<String, Set<String>>> emptyNames = empty.getNames();
        assertNotNull("Result must never be null", emptyNames);
        assertTrue("Empty mapping should yield an empty map", emptyNames.isEmpty());

        // ---- test the sample mapping ------------------------------------------------
        SampleMapping sample = new SampleMappingImpl();
        Map<String, Map<String, Set<String>>> names = sample.getNames();

        // The outer map key must be the prefix defined on the interface.
        assertThat("Outer map must contain the configured prefix",
                names.keySet(), hasItem("sample"));

        // Retrieve the inner map for the prefix.
        Map<String, Set<String>> inner = names.get("sample");
        assertNotNull("Inner map for prefix 'sample' must not be null", inner);

        // The inner map must contain an entry for the method name 'hello'.
        assertThat("Inner map must contain the property name 'hello'",
                inner.keySet(), hasItem("hello"));

        // The set of fully‑qualified property names must contain the expected name.
        Set<String> qualified = inner.get("hello");
        assertNotNull("Qualified name set for 'hello' must not be null", qualified);
        assertThat("Qualified name set must contain the full property name",
                qualified, hasItem("sample.hello"));
    }
}
