package io.smallrye.config;

import io.smallrye.config.ConfigValueMapView;
import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collection;
import java.util.Arrays;

/**
 * Fixed test for {@link ConfigValueMapView#containsValue(Object)}.
 *
 * The original test failed to compile because the generic type inferred for
 * {@code view.values()} was {@code Collection<String>}, while the stub attempted
 * to return a {@code Collection<ConfigValue>}.  By explicitly specifying the
 * generic type in the {@code Mockito.when(...)} call we guide the compiler
 * to the correct type and avoid the mismatch.
 */
public class ConfigValueMapView_containsValue_4_SBTest {

    @Test
    public void testContainsValue() {
        // Create a mock ConfigValueMapView that calls real methods unless stubbed
        ConfigValueMapView view = Mockito.mock(ConfigValueMapView.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a collection of ConfigValue objects to be returned by values()
        ConfigValue cv1 = Mockito.mock(ConfigValue.class);
        ConfigValue cv2 = Mockito.mock(ConfigValue.class);
        Collection<ConfigValue> values = Arrays.asList(cv1, cv2);

        // Stub the values() method to return our prepared collection.
        // The explicit generic type argument forces the compiler to treat the
        // stubbing as returning Collection<ConfigValue>.
        Mockito.<Collection<ConfigValue>>when(view.values()).thenReturn(values);

        // The map should report that it contains cv1 (present in the collection)
        assertTrue("containsValue should return true for an element present in values()",
                view.containsValue(cv1));

        // The map should report false for an object that is not in the collection
        Object notPresent = new Object();
        assertFalse("containsValue should return false for an element not present in values()",
                view.containsValue(notPresent));
    }
}
