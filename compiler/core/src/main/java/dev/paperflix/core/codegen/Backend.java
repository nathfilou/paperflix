package dev.paperflix.core.codegen;

import dev.paperflix.core.ir.Ir;
import java.util.Map;

public interface Backend {
    String name();
    Map<String, String> generate(Ir ir);
}