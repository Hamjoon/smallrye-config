package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
// helper to create in‑memory ConfigSource
// import static io.smallrye.config.KeyValuesConfigSource.config;

// helper to create in‑memory ConfigSource
@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getIndexedValues_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a SmallRyeConfig instance that contains a few indexed properties.
         * The {@code KeyValuesConfigSource.config} helper creates an in‑memory
         * ConfigSource from the supplied key/value pairs.
         */
        config = new SmallRyeConfigBuilder().withSources(config("my.values[0]", "one"), config("my.values[1]", "two"), // another set used by the exception test – deliberately omitted
        config("other.prop", "value")).build();
    }

    private static Stream<Arguments> provideSuccessfulStringScenarios() {
        return Stream.of(Arguments.of("app.servers", new String[] { "server1.example.com", "server2.example.com", "server3.example.com" }, List.of("server1.example.com", "server2.example.com", "server3.example.com")));
    }

    @Test
    void getIndexedValues_returnsCollectionOfStrings() {
        // Obtain the String converter that SmallRyeConfig registers by default.
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        // Use an ArrayList as the concrete collection implementation.
        IntFunction<List<String>> factory = ArrayList::new;
        List<String> values = config.getIndexedValues("my.values", stringConverter, factory);
        assertEquals(List.of("one", "two"), values);
    }

    @Test
    void getIndexedValues_returnsCollectionOfIntegers_usingConverter() {
        // Provide an explicit Integer converter (the default one is already registered).
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<List<Integer>> factory = ArrayList::new;
        List<Integer> values = config.getIndexedValues("my.values", intConverter, factory);
        assertEquals(List.of(1, 2), values);
    }

    @Test
    void getIndexedValues_throwsWhenNoIndexedProperties() {
        Converter<String> stringConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<List<String>> factory = ArrayList::new;
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("non.existent", stringConverter, factory));
        assertTrue(ex.getMessage().contains("non.existent"));
    }

    @Test
    void getIndexedValues_successfulStringValues() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.servers[0]", "server1.example.com"), config("app.servers[1]", "server2.example.com"), config("app.servers[2]", "server3.example.com")).build();
        Converter<String> stringConverter = Converters.stringConverter();
        List<String> result = cfg.getIndexedValues("app.servers", stringConverter, ArrayList::new);
        assertEquals(List.of("server1.example.com", "server2.example.com", "server3.example.com"), result);
    }

    @Test
    void getIndexedValues_successfulIntegerValues_LinkedHashSet() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.ports[0]", "8080"), config("app.ports[1]", "8443")).build();
        Converter<Integer> intConverter = Converters.integerConverter();
        LinkedHashSet<Integer> result = cfg.getIndexedValues("app.ports", intConverter, LinkedHashSet::new);
        assertEquals(Set.of(8080, 8443), result);
        // Preserve insertion order – LinkedHashSet iteration order must match index order
        assertEquals(List.of(8080, 8443), List.copyOf(result));
    }

    @Test
    void getIndexedValues_propertyNotFound_throws() {
        Converter<String> stringConverter = Converters.stringConverter();
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getIndexedValues("missing.property", stringConverter, ArrayList::new));
        assertTrue(ex.getMessage().contains("missing.property"));
    }

    @Test
    void getIndexedValues_nonConsecutiveIndexes() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.hosts[0]", "hostA.example.com"), // index 1 is deliberately missing
        config("app.hosts[2]", "hostC.example.com")).build();
        List<String> result = cfg.getIndexedValues("app.hosts", Converters.stringConverter(), ArrayList::new);
        assertEquals(List.of("hostA.example.com", "hostC.example.com"), result);
    }

    @Test
    void getIndexedValues_duplicateIndex_lastWins() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(// first definition
        config("app.urls[0]", "http://first.example.com"), // later source overrides the same index
        config("app.urls[0]", "http://final.example.com")).build();
        List<String> result = cfg.getIndexedValues("app.urls", Converters.stringConverter(), ArrayList::new);
        assertEquals(List.of("http://final.example.com"), result);
    }

    @Test
    void getIndexedValues_customCollection_LinkedList() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.services[0]", "svc1"), config("app.services[1]", "svc2"), config("app.services[2]", "svc3")).build();
        LinkedList<String> result = cfg.getIndexedValues("app.services", Converters.stringConverter(), LinkedList::new);
        assertEquals(List.of("svc1", "svc2", "svc3"), result);
    }

    @Test
    void getIndexedValues_converterThrowsNumberFormatException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.ports[0]", "8080"), config("app.ports[1]", "not.an.int")).build();
        Converter<Integer> intConverter = Converters.integerConverter();
        NumberFormatException ex = assertThrows(NumberFormatException.class, () -> cfg.getIndexedValues("app.ports", intConverter, ArrayList::new));
        assertTrue(ex.getMessage().contains("not.an.int"));
    }

    @Test
    void getIndexedValues_nullConverter_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getIndexedValues("app.servers", null, ArrayList::new));
        // Message is not defined by the implementation; we only assert the exception type.
    }

    @Test
    void getIndexedValues_nullCollectionFactory_throwsNPE() {
        NullPointerException ex = assertThrows(NullPointerException.class, () -> config.getIndexedValues("app.servers", Converters.stringConverter(), null));
    }

    @Test
    void getIndexedValues_emptyStringValues() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.emptyValues[0]", ""), config("app.emptyValues[1]", "")).build();
        List<String> result = cfg.getIndexedValues("app.emptyValues", Converters.stringConverter(), ArrayList::new);
        assertEquals(List.of("", ""), result);
    }

    @ParameterizedTest(name = "{index} => name={0}, expected={2}")
    @MethodSource("provideSuccessfulStringScenarios")
    void getIndexedValues_parameterisedString(String name, String[] values, List<String> expected) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        for (int i = 0; i < values.length; i++) {
            builder.withSources(config(name + "[" + i + "]", values[i]));
        }
        SmallRyeConfig cfg = builder.build();
        List<String> result = cfg.getIndexedValues(name, Converters.stringConverter(), ArrayList::new);
        assertEquals(expected, result);
    }
}