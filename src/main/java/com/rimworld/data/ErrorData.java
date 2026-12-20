package com.rimworld.data;

import java.nio.file.Path;

public record ErrorData(Path file, String name, String message) {
}
