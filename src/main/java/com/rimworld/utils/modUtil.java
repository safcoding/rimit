package com.rimworld.utils;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import com.rimworld.data.ModData;

public class modUtil {

    public static ModData getMod (Document doc){
    Node modNameNode = doc.getElementsByTagName("name").item(0);
    String name = modNameNode.getTextContent();

    Node modPackageIdNode = doc.getElementsByTagName("packageId").item(0);
    String modPacakgeId = modPackageIdNode.getTextContent();

    List<String> dependencies = new ArrayList<>();
    NodeList modDependencyList = doc.getElementsByTagName("modDependencies");
    if (modDependencyList.getLength() > 0){
        Element mod = (Element) modDependencyList.item(0);
        NodeList liList = mod.getElementsByTagName("li");

        for(int i=0; i < liList.getLength(); i++){
            Element liElement = (Element) liList.item(i);
            NodeList dependencyIdNodeList = liElement.getElementsByTagName("packageId");
            String packageId = dependencyIdNodeList.item(0).getTextContent().trim();
            dependencies.add(packageId);
        }
    } else {
        System.out.println("No dependencies detected (" + name + ")");
    }
    return new ModData(name, modPacakgeId, dependencies);
    }

    public static Document readXML(Path modPath) throws Exception{
        DocumentBuilderFactory dbFactory = DocumentBuilderFactory.newInstance();
        DocumentBuilder dBuilder = dbFactory.newDocumentBuilder();

        Document doc = dBuilder.parse(modPath.toFile());
        doc.getDocumentElement().normalize();
        
        return doc;
    }
}
