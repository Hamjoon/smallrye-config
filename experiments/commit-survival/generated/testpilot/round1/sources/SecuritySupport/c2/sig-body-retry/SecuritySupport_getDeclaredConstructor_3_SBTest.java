package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link SecuritySupport#getDeclaredConstructor(Class, Class[])}.
 */
public class SecuritySupport_getDeclaredConstructor_3_SBTest {

    // A simple class with a private constructor that we can reflectively obtain.
    static class TestClass {
        private final String str;
        private final int num;

        private TestClass(String str, int num) {
            this.str = str;
            this.num = num;
        }

        String getStr() {
            return str;
        }

        int getNum() {
            return num;
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // Preserve the original security manager so we can restore it after the test.
        SecurityManager original = System.getSecurityManager();
        try {
            // Install a (permissive) security manager to force the privileged‑action branch.
            System.setSecurityManager(new SecurityManager());

            // -----------------------------------------------------------------
            // Successful retrieval of an existing private constructor.
            // -----------------------------------------------------------------
            @SuppressWarnings("unchecked")
            Constructor<TestClass> ctor = (Constructor<TestClass>) SecuritySupport.getDeclaredConstructor(
                    TestClass.class, String.class, int.class);
            assertNotNull("Constructor should not be null", ctor);
            assertEquals("Constructor should have two parameters", 2, ctor.getParameterTypes().length);
            assertEquals("First parameter type", String.class, ctor.getParameterTypes()[0]);
            assertEquals("Second parameter type", int.class, ctor.getParameterTypes()[1]);

            // The constructor is private; make it accessible and instantiate the class.
            ctor.setAccessible(true);
            TestClass instance = ctor.newInstance("hello", 42);
            assertNotNull("Instance created via reflection should not be null", instance);
            assertEquals("hello", instance.getStr());
            assertEquals(42, instance.getNum());

            // -----------------------------------------------------------------
            // Attempt to retrieve a non‑existent constructor – should throw.
            // -----------------------------------------------------------------
            try {
                SecuritySupport.getDeclaredConstructor(TestClass.class, double.class);
                fail("Expected NoSuchMethodException for a constructor that does not exist");
            } catch (NoSuchMethodException expected) {
                // Expected path – test passes.
            }
        } finally {
            // Restore the original security manager to avoid side effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
