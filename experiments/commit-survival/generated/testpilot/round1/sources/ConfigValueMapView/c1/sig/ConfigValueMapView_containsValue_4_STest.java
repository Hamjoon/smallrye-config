package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link ConfigValueMapView#containsValue(Object)}.
 */
public class ConfigValueMapView_containsValue_4_STest {

    @Test
    public void testContainsValue() throws Exception {
        // -----------------------------------------------------------------
        // Prepare a backing map with two distinct ConfigValue instances.
        // -----------------------------------------------------------------
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);

        Map<String, ConfigValue> backing = new HashMap<>();
        backing.put("first", cv1);
        backing.put("second", cv2);

        // -----------------------------------------------------------------
        // ConfigValueMapView does not expose a public constructor that takes a
        // Map, but it does have a package‑private one.  Use reflection to
        // obtain it and create an instance.
        // -----------------------------------------------------------------
        ConfigValueMapView view;
        try {
            java.lang.reflect.Constructor<ConfigValueMapView> ctor =
                    ConfigValueMapView.class.getDeclaredConstructor(Map.class);
            ctor.setAccessible(true);
            view = ctor.newInstance(backing);
        } catch (NoSuchMethodException e) {
            // Fallback – if the implementation changed, try the no‑arg ctor
            // and rely on the internal map being mutable via reflection.
            view = new ConfigValueMapView();
            java.lang.reflect.Field f = ConfigValueMapView.class.getDeclaredField("map");
            f.setAccessible(true);
            f.set(view, backing);
        }

        // -----------------------------------------------------------------
        // Positive cases – the map contains the exact ConfigValue objects.
        // -----------------------------------------------------------------
        assertTrue("containsValue should return true for cv1", view.containsValue(cv1));
        assertTrue("containsValue should return true for cv2", view.containsValue(cv2));

        // -----------------------------------------------------------------
        // Negative cases – a different object, null and an unrelated type.
        // -----------------------------------------------------------------
        ConfigValue other = Mockito.mock(ConfigValue.class);
        assertFalse("containsValue should return false for a value not present", view.containsValue(other));
        assertFalse("containsValue should return false for null", view.containsValue(null));
        assertFalse("containsValue should return false for an object of another type",
                view.containsValue("not a ConfigValue"));
    }
}
