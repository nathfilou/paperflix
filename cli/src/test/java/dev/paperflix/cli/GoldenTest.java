package dev.paperflix.cli;

import dev.paperflix.backend.geyser.GeyserMappingBackend;
import dev.paperflix.backend.paper.PaperBackend;
import dev.paperflix.core.codegen.Backend;
import dev.paperflix.core.ir.Ir;
import dev.paperflix.core.parser.IrParser;
import dev.paperflix.core.validate.IrValidator;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GoldenTest {

    @TestFactory
    Stream<DynamicTest> golden() throws Exception {
        Path goldenRoot = Path.of("..", "tests", "golden").toAbsolutePath().normalize();
        if (!Files.exists(goldenRoot)) return Stream.empty();

        List<DynamicTest> tests = new ArrayList<>();
        try (var dirs = Files.list(goldenRoot)) {
            for (Path caseDir : dirs.filter(Files::isDirectory).sorted().toList()) {
                String name = caseDir.getFileName().toString();
                tests.add(DynamicTest.dynamicTest(name, () -> runCase(caseDir)));
            }
        }
        return tests.stream();
    }

    private void runCase(Path caseDir) throws Exception {
        Path input = caseDir.resolve("input.yml");
        Path expectedRoot = caseDir.resolve("expected");
        assertTrue(Files.exists(input), "input.yml manquant: " + input);

        String content = Files.readString(input);
        List<String> errors = IrValidator.validate(content);
        assertTrue(errors.isEmpty(), "IR invalide: " + errors);

        Ir ir = IrParser.parse(content);

        Map<String, Backend> backends = new LinkedHashMap<>();
        backends.put("paper", new PaperBackend());
        backends.put("bedrock", new GeyserMappingBackend());

        for (var entry : backends.entrySet()) {
            String targetName = entry.getKey();
            Backend backend = entry.getValue();
            Map<String, String> generated = backend.generate(ir);
            for (var fileEntry : generated.entrySet()) {
                Path expectedFile = expectedRoot.resolve(targetName).resolve(fileEntry.getKey());
                assertTrue(Files.exists(expectedFile), "Attendu manquant: " + expectedFile);
                String expected = Files.readString(expectedFile).replace("\r\n", "\n");
                String actual = fileEntry.getValue().replace("\r\n", "\n");
                assertEquals(expected, actual, "Diff dans " + expectedFile);
            }
        }
    }
}