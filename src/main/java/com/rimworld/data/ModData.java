package com.rimworld.data;

import java.util.List;

public record ModData(String name, String packageId, List<String> dependencies) {}