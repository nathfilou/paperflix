package dev.paperflix.core.parser;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import dev.paperflix.core.ir.Ir;

import java.io.IOException;
import java.nio.file.Path;

public final class IrParser {
    private static final ObjectMapper MAPPER = new ObjectMapper(new YAMLFactory());

    private IrParser() {}

    public static Ir parse(Path file) throws IOException {
        return MAPPER.readValue(file.toFile(), Ir.class);
    }

    public static Ir parse(String yaml) throws IOException {
        return MAPPER.readValue(yaml, Ir.class);
    }
}