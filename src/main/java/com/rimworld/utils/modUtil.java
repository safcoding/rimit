package com.rimworld.utils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.rimworld.data.ModData;

public class modUtil {

    public static ModData getMod(Document doc) {
        Node modNameNode = doc.getElementsByTagName("name").item(0);
        String name = modNameNode.getTextContent();

        // Read packageId directly under ModMetaData so a dependency's packageId
        // cannot accidentally be used as this mod's ID.
        String modPackageId = getDirectChildText(doc.getDocumentElement(), "packageId");

        List<String> dependencies = new ArrayList<>();
        NodeList modDependencyList = doc.getElementsByTagName("modDependencies");
        if (modDependencyList.getLength() > 0) {
            Element mod = (Element) modDependencyList.item(0);
            NodeList liList = mod.getElementsByTagName("li");

            for (int i = 0; i < liList.getLength(); i++) {
                Element liElement = (Element) liList.item(i);
                NodeList dependencyIdNodeList = liElement.getElementsByTagName("packageId");
                String packageId = dependencyIdNodeList.item(0).getTextContent().trim();
                dependencies.add(packageId);
            }
        }
        return new ModData(name, modPackageId, dependencies);
    }

    public static Document readXML(Path modPath) throws Exception {
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

        Document doc = dBuilder.parse(modPath.toFile());
        doc.getDocumentElement().normalize();

        return doc;
    }

    public static void sortMods(List<ModData> allMods) {
        Map<String, ModData> modsHashmap = appendMap(allMods);

    }

    private static Map<String, ModData> appendMap(List<ModData> allMods) {
        int modsWithoutPackageId = 0;
        Map<String, ModData> modsById = new HashMap<>();

        for (ModData mod : allMods) {
            if (mod.packageId() == null || mod.packageId().isBlank()) {
                modsWithoutPackageId++;
                continue;
            }
            ModData previous = modsById.putIfAbsent(mod.packageId(), mod);
            if (previous != null) {
                throw new IllegalStateException(
                        "Duplicate package ID '" + mod.packageId() + "' found for '"
                                + previous.name() + "' and '" + mod.name() + "'");
            }
        }
        System.out.printf("%d mods without package Ids", modsWithoutPackageId);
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
