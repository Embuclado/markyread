package com.markyread.model;

import java.io.IOException;
import java.nio.file.Path;

public interface ExportableMarkdown {
    String generarContenidoMarkdown();
    Path exportarAMarkdown(Path directorioDestino) throws IOException;
}