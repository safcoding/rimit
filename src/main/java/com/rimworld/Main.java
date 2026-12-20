package com.rimworld;

import java.io.IOException;
import java.nio.file.DirectoryIteratorException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.ParserConfigurationException;

import org.xml.sax.SAXException;

import com.rimworld.data.ErrorData;
import com.rimworld.data.ModData;
import com.rimworld.utils.ModUtil;

public class Main {
    public static void main(String[] args) {
        Path steamMods = Path.of("C:/Program Files (x86)/Steam/steamapps/workshop/content/294100");

        List<ModData> allMods = new ArrayList<>();
        List<ErrorData> allErrors = new ArrayList<>();

        try {
            loadMods(steamMods, allMods, allErrors);
        } catch (IOException | DirectoryIteratorException e) {
            allErrors.add(new ErrorData(steamMods, "Workshop folder", "Could not read folder: " + e.getMessage()));
            printErrors(allErrors);
            return;
        }

        List<ModData> sortedMods;
        try {
            sortedMods = ModUtil.sortMods(allMods);
        } catch (IllegalStateException e) {
            allErrors.add(new ErrorData(steamMods, "Load order", e.getMessage()));
            printErrors(allErrors);
            return;
        }

        System.out.printf("%nMod load order (%d mods)%n", sortedMods.size());
        System.out.println("------------------------------");
        for (int i = 0; i < sortedMods.size(); i++) {
            ModData mod = sortedMods.get(i);
            System.out.printf("%3d. %s [%s]%n", i + 1, mod.name(), mod.packageId());
        }
        printErrors(allErrors);
    }

    private static void loadMods(Path steamMods, List<ModData> allMods, List<ErrorData> allErrors)
            throws IOException {
        try (DirectoryStream<Path> modDir = Files.newDirectoryStream(steamMods)) {
            for (Path modFolder : modDir) {
                Path aboutXml = modFolder.resolve("About").resolve("About.xml");

                if (Files.exists(aboutXml)) {
                    try {
                        ModUtil.getMod(ModUtil.readXML(aboutXml), aboutXml, allErrors)
                                .ifPresent(allMods::add);
                    } catch (IOException | SAXException | ParserConfigurationException e) {
                        allErrors.add(new ErrorData(aboutXml, modFolder.getFileName().toString(),
                                "Could not read XML: " + e.getMessage()));
                    }
                }
            }
        }
    }

    private static void printErrors(List<ErrorData> errors) {
        if (errors.isEmpty()) {
            return;
        }
        System.out.printf("%nIssues (%d)%n", errors.size());
        System.out.println("------------------------------");
        for (ErrorData error : errors) {
            System.out.printf("- %s: %s%n  %s%n", error.name(), error.message(), error.file());
        }
    }

}

/*
 * 1. store the fetched thingies into an object ✅
 * a. name ✅
 * b. description (optional) -> did packageId
 * c. dependencies to load before ✅
 *
 * 2. put the objects in an array? is an array suitable?
 * a. Make it go thru the mod folder ✅
 * b. Make an Arraylist to store modlist ✅
 *
 * 2a. configure maven for this project ✅
 *
 * 3. sort?
 * ?. i have no idea how they sort the mods rn
 * kahns algorithgm to sort (partial pair?)
 * ?. Make a HashMap to index mod so sorting is faster (but y?)
 *
 *
 * Done ✅
 * - Reads Steam Workshop mods from About.xml.
 * - Stores mod names, package IDs and loadAfter rules.
 * - Normalizes package IDs.
 * - Sorts mods using Kahn’s algorithm.
 * - Prints the numbered load order.
 *
 * Next for MVP
 * 1. Handle missing package IDs without crashing.
 * 2. Stop sorting if a dependency cycle exists.
 * 3. Check the output with a few small mod examples.
 * 4. Read ModsConfig.xml to identify active mods.
 * 5. Save the sorted order back to ModsConfig.xml with a backup.
 */
