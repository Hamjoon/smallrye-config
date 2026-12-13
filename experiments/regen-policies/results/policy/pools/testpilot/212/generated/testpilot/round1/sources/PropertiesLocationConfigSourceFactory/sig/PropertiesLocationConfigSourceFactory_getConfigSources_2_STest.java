package io.smallrye.config;

import io.smallrye.config.PropertiesLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertiesLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() throws IOException {
        // ----- arrange -------------------------------------------------------
        // create a temporary properties file (its content is irrelevant for this test)
        File tempFile = File.createTempFile("test", ".properties");
        tempFile.deleteOnExit();
        try (FileWriter writer = new FileWriter(tempFile)) {
            writer.write("dummyKey=dummyValue\n");
        }

        // set the system property that the factory looks for
        System.setProperty("smallrye.config.locations", tempFile.getAbsolutePath());

        // mock the ConfigSourceContext
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        Mockito.when(context.getClassLoader()).thenReturn(classLoader);

        // a mock ConfigSource that we expect to be returned
        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        Mockito.when(context.getConfigSources(Mockito.eq(classLoader), Mockito.anyIterable()))
               .thenReturn(Collections.singleton(mockSource));

        // instantiate the factory under test
        PropertiesLocationConfigSourceFactory factory = new PropertiesLocationConfigSourceFactory();

        // ----- act -----------------------------------------------------------
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // ----- assert --------------------------------------------------------
        assertNotNull("Result must not be null", result);
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertThat("Exactly one ConfigSource should be returned", resultList, hasSize(1));
        assertSame("The returned ConfigSource must be the mock we supplied", mockSource, resultList.get(0));

        // verify that the context was asked for ConfigSources with the correct location
        ArgumentCaptor<Iterable<String>> locationsCaptor = ArgumentCaptor.forClass(Iterable.class);
        Mockito.verify(context).getConfigSources(Mockito.eq(classLoader), locationsCaptor.capture());
        Iterable<String> capturedLocations = locationsCaptor.getValue();
        assertThat("The location passed to the context must match the system property",
                capturedLocations, contains(tempFile.getAbsolutePath()));

        // ----- cleanup -------------------------------------------------------
        System.clearProperty("smallrye.config.locations");
    }
}
