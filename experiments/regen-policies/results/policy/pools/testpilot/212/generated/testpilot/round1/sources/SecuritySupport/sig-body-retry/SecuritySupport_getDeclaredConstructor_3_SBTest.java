package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class SecuritySupport_getDeclaredConstructor_3_SBTest {

    // Simple class with a private constructor to exercise reflection
    private static class Sample {
        final String s;
        final int i;

        private Sample(String s, int i) {
            this.s = s;
            this.i = i;
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // ---- happy path: retrieve the private constructor ----
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(
                Sample.class,
                String.class,
                int.class);

        assertNotNull("Constructor should not be null", ctor);
        assertEquals("Constructor should have two parameters", 2, ctor.getParameterCount());

        // The constructor is private; make it accessible for instantiation
        ctor.setAccessible(true);
        Sample instance = (Sample) ctor.newInstance("test", 42);
        assertEquals("test", instance.s);
        assertEquals(42, instance.i);

        // ---- error path: request a non‑existent constructor ----
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, String.class);
            fail("Expected NoSuchMethodException because the signature does not match any constructor");
        } catch (NoSuchMethodException expected) {
            // expected outcome
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("Sample"));
        }
    }
}
