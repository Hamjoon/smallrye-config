package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingContext#constructObject(String)}.
 */
public class ConfigMappingContext_constructObject_3_SBTest {

    /**
     * Creates a {@link ConfigMappingContext} instance using reflection.
     * <p>
     * The {@code ConfigMappingContext} class does not expose a public no‑arg constructor.
     * This helper picks the first declared constructor (regardless of its visibility),
     * makes it accessible and invokes it with {@code null} arguments for all parameters.
     * This works for the current SmallRye Config implementation where the constructor
     * parameters are either configuration objects or other optional collaborators.
     *
     * @return a new {@code ConfigMappingContext} instance
     * @throws Exception if reflection fails
     */
    private ConfigMappingContext createContext() throws Exception {
        Constructor<?>[] ctors = ConfigMappingContext.class.getDeclaredConstructors();
        if (ctors.length == 0) {
            throw new IllegalStateException("No constructors found for ConfigMappingContext");
        }
        Constructor<?> ctor = ctors[0];
        ctor.setAccessible(true);
        Object[] args = new Object[ctor.getParameterCount()]; // all nulls
        return (ConfigMappingContext) ctor.newInstance(args);
    }

    @Test
    public void testConstructObject() throws Exception {
        // -----------------------------------------------------------------
        // Obtain a ConfigMappingContext instance via reflection.
        // -----------------------------------------------------------------
        ConfigMappingContext context = createContext();

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        ConfigMappingContext.ObjectCreator<?> creator = context.constructObject("my.test.path");

        // -----------------------------------------------------------------
        // Basic sanity checks.
        // -----------------------------------------------------------------
        assertNotNull("ObjectCreator must not be null", creator);
        assertTrue("Returned instance must implement ObjectCreator",
                creator instanceof ConfigMappingContext.ObjectCreator);

        // -----------------------------------------------------------------
        // Verify that the path supplied to constructObject is stored inside
        // the ObjectCreator. The field is private, so we access it via reflection.
        // -----------------------------------------------------------------
        Field pathField = creator.getClass().getDeclaredField("path");
        pathField.setAccessible(true);
        String storedPath = (String) pathField.get(creator);
        assertEquals("The stored path must match the argument passed to constructObject",
                "my.test.path", storedPath);

        // -----------------------------------------------------------------
        // Additional check: constructing with an empty string should store an
        // empty path without throwing.
        // -----------------------------------------------------------------
        ConfigMappingContext.ObjectCreator<?> emptyCreator = context.constructObject("");
        assertNotNull("ObjectCreator for empty path must not be null", emptyCreator);
        Field emptyPathField = emptyCreator.getClass().getDeclaredField("path");
        emptyPathField.setAccessible(true);
        String emptyPath = (String) emptyPathField.get(emptyCreator);
        assertEquals("Empty path must be stored as an empty string", "", emptyPath);
    }
}
