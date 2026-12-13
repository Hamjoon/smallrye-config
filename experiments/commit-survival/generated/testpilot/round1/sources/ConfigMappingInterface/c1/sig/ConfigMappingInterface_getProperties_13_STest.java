package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Arrays;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getProperties_13_STest {

    // Dummy configuration interface used only for reflection in the test
    interface DummyConfig {
        String getFirst();

        int getSecond();

        boolean isThird();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Obtain all declared methods of the dummy interface
        Method[] allMethods = DummyConfig.class.getDeclaredMethods();
        // Ensure we really have three methods (sanity check)
        assertEquals(3, allMethods.length);

        // -----------------------------------------------------------------
        // 1️⃣ Full‑range extraction (si = 0, ti = allMethods.length)
        // -----------------------------------------------------------------
        Property[] fullProps = ConfigMappingInterface.getProperties(allMethods, 0, allMethods.length);
        assertNotNull(fullProps);
        assertEquals(allMethods.length, fullProps.length);

        // Verify that each Property refers to the correct Method instance
        for (int i = 0; i < fullProps.length; i++) {
            Property p = fullProps[i];
            // The Property class stores the original Method in a field named "method"
            Method methodFromProperty = (Method) Property.class.getDeclaredField("method")
                    .apply(Field::setAccessible, true)
                    .apply(Field::get, p);
            assertSame("Property at index " + i + " should wrap the correct method",
                    allMethods[i], methodFromProperty);
        }

        // -----------------------------------------------------------------
        // 2️⃣ Slice extraction (si = 1, ti = 2) – should return only the second method
        // -----------------------------------------------------------------
        Property[] sliceProps = ConfigMappingInterface.getProperties(allMethods, 1, 2);
        assertNotNull(sliceProps);
        assertEquals(1, sliceProps.length);

        Property sliceProp = sliceProps[0];
        Method sliceMethod = (Method) Property.class.getDeclaredField("method")
                .apply(Field::setAccessible, true)
                .apply(Field::get, sliceProp);
        assertSame("Slice should contain only the second method", allMethods[1], sliceMethod);

        // -----------------------------------------------------------------
        // 3️⃣ Empty range (si = ti) – should return an empty array, never null
        // -----------------------------------------------------------------
        Property[] emptyProps = ConfigMappingInterface.getProperties(allMethods, 0, 0);
        assertNotNull(emptyProps);
        assertEquals(0, emptyProps.length);
    }
}
