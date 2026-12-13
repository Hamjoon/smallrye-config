package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Set;

/**
 * Test for {@link ConfigurableConfigSource#getName()}.
 */
public class ConfigurableConfigSource_getName_4_SBTest {

    @Test
    public void testGetName() {
        // a dummy factory whose class name we will compare against
        class DummyFactory {}
        DummyFactory dummyFactory = new DummyFactory();

        // create a concrete instance of ConfigurableConfigSource.
        // Only the abstract methods required by the class are implemented minimally.
        ConfigurableConfigSource source = new ConfigurableConfigSource() {
            @Override
            public int getOrdinal() {
                return 0;
            }

            @Override
            public String getValue(String name) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }
        };

        // inject the dummy factory into the private 'factory' field via reflection
        try {
            Field factoryField = ConfigurableConfigSource.class.getDeclaredField("factory");
            factoryField.setAccessible(true);
            factoryField.set(source, dummyFactory);
        } catch (Exception e) {
            fail("Failed to set factory field via reflection: " + e);
        }

        // verify that getName() returns the fully‑qualified class name of the factory
        assertEquals(DummyFactory.class.getName(), source.getName());
    }
}
