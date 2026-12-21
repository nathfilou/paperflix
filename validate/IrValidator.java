package dev.paperflix.core.validate;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;

import java.io.InputStream;
import java.util.List;
import java.util.Set;

public final class IrValidator {
    private static final JsonSchema SCHEMA = loadSchema();

    private IrValidator() {}

    private static JsonSchema loadSchema() {
        try (InputStream in = IrValidator.class.getResourceAsStream("/ir/v1/ir.schema.json")) {
            var factory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V202012);
            return factory.getSchema(in);
        } catch (Exception e) {
            throw new IllegalStateException("Cannot load IR schema", e);
        }
    }

    public static List<String> validate(String yamlContent) throws Exception {
        ObjectMapper yaml = new ObjectMapper(new YAMLFactory());
        JsonNode node = yaml.readTree(yamlContent);
        // Convertit YAML en arbre JSON-like pour le validateur
        ObjectMapper json = new ObjectMapper();
        JsonNode jsonNode = json.valueToTree(node);
        Set<ValidationMessage> errors = SCHEMA.validate(jsonNode);
        return errors.stream().map(ValidationMessage::getMessage).toList();
    }
}