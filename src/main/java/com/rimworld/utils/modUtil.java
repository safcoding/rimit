package com.rimworld.utils;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.helpers.DefaultHandler;

import com.rimworld.data.ErrorData;
import com.rimworld.data.ModData;

public class ModUtil {

    public static Optional<ModData> getMod(Document doc, Path file, List<ErrorData> errors) {
        String name = getDirectChildText(doc.getDocumentElement(), "name");
        if (name == null || name.isBlank()) {
            errors.add(new ErrorData(file, "Unknown mod", "Missing mod name"));
            return Optional.empty();
        }

        // Read packageId directly under ModMetaData so a dependency's packageId
        // cannot accidentally be used as this mod's ID.
        String modPackageId = getDirectChildText(doc.getDocumentElement(), "packageId");
        if (modPackageId == null || modPackageId.isBlank()) {
            errors.add(new ErrorData(file, name, "Missing package ID"));
            return Optional.empty();
        }
        modPackageId = modPackageId.toLowerCase(Locale.ROOT);

        List<String> dependencies = new ArrayList<>();
        NodeList modDependencyList = doc.getElementsByTagName("loadAfter");
        if (modDependencyList.getLength() > 0) {
            Element mod = (Element) modDependencyList.item(0);
            NodeList liList = mod.getElementsByTagName("li");

            for (int i = 0; i < liList.getLength(); i++) {
                Element liElement = (Element) liList.item(i);
                String packageId = liElement.getTextContent().trim().toLowerCase(Locale.ROOT);
                dependencies.add(packageId);
            }
        }
        return Optional.of(new ModData(name, modPackageId, dependencies));
    }

    public static Document readXML(Path modPath) throws ParserConfigurationException, IOException, SAXException {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();
        dBuilder.setErrorHandler(new DefaultHandler() {
            @Override
            public void error(SAXParseException e) throws SAXException {
                throw e;
            }

            @Override
            public void fatalError(SAXParseException e) throws SAXException {
                throw e;
            }
        });

        Document doc = dBuilder.parse(modPath.toFile());
        doc.getDocumentElement().normalize();

        return doc;
    }

    public static List<ModData> sortMods(List<ModData> allMods) {
        Map<String, ModData> modsById = indexMods(allMods);

        Map<String, Integer> unmetDependenciesCount = new HashMap<>();
        Map<String, List<String>> modsWaitingOn = new HashMap<>();
        Queue<String> readyMods = new ArrayDeque<>();
        List<ModData> sortedMods = new ArrayList<>();

        for (String modId : modsById.keySet()) { // initialize every mod with a list of dependents and prerequisite mods
                                                 // needed
            unmetDependenciesCount.put(modId, 0);
            modsWaitingOn.put(modId, new ArrayList<>());
        }

        for (Map.Entry<String, ModData> entry : modsById.entrySet()) {
            String currentModId = entry.getKey();
            ModData currentMod = entry.getValue();
            List<String> prereqModList = currentMod.dependencies();

            for (String prereqMod : prereqModList) {
                if (modsById.containsKey(prereqMod)) {
                    int currentCount = unmetDependenciesCount.get(currentModId);
                    unmetDependenciesCount.put(currentModId, currentCount + 1);
                    modsWaitingOn.get(prereqMod).add(currentModId);
                }
            }
        }

        for (Map.Entry<String, Integer> mod : unmetDependenciesCount.entrySet()) {
            Integer dependenciesLeft = mod.getValue();
            String modId = mod.getKey();

            if (dependenciesLeft == 0) {
                readyMods.add(modId);
            }
        }

        while (!readyMods.isEmpty()) {
            String currentMod = readyMods.poll();

            sortedMods.add(modsById.get(currentMod));
            for (String waitingMod : modsWaitingOn.get(currentMod)) {
                int count = unmetDependenciesCount.get(waitingMod);

                unmetDependenciesCount.put(waitingMod, count - 1);

                if (count - 1 == 0) {
                    readyMods.add(waitingMod);
                }
            }
        }
        if (sortedMods.size() != modsById.size()) {
            throw new IllegalStateException("Dependency cycle prevents sorting all mods");
        }

        return sortedMods;
    }

    private static Map<String, ModData> indexMods(List<ModData> allMods) {
        Map<String, ModData> modsById = new HashMap<>();

        for (ModData mod : allMods) {
            if (mod.packageId() == null || mod.packageId().isBlank()) {
                continue;
            }
            ModData previous = modsById.putIfAbsent(mod.packageId(), mod);
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate package ID '" + mod.packageId() + "' found for '"
                                + previous.name() + "' and '" + mod.name() + "'");
            }
        }
        return modsById;
    }

    private static String getDirectChildText(Element parent, String tagName) {
        NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            Node child = children.item(i);
            if (child instanceof Element element && element.getTagName().equals(tagName)) {
                return element.getTextContent().trim();
            }
        }
        return null;
    }

}
