package com.rimworld;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.rimworld.data.ModData;
import com.rimworld.utils.modUtil;

public class Main {
    public static void main(String[] args) {
        Path steamMods = Path.of("C:/Program Files (x86)/Steam/steamapps/workshop/content/294100");

        List<ModData> allMods = new ArrayList<>();

        try (DirectoryStream<Path> modDir = Files.newDirectoryStream(steamMods)){
                for (Path modFolder : modDir){
                    Path aboutXml = modFolder.resolve("About").resolve("About.xml");

                    if (Files.exists(aboutXml)) {
                        ModData mod = modUtil.getMod(modUtil.readXML(aboutXml));
                        allMods.add(mod);
                    }
                }

                Map<String, ModData> modsById = modUtil.sortMods(allMods);

                System.out.printf("Loaded %d mods; indexed %d by package ID.%n",
                    allMods.size(), modsById.size());

        } catch (Exception e){
            e.printStackTrace();
        }
    }

}

/*
1. store the fetched thingies into an object                    ✅
    a. name                                                     ✅
    b. description (optional) -> did packageId 
    c. dependencies to load before                              ✅

2. put the objects in an array? is an array suitable?
    a. Make it go thru the mod folder                           ✅
    b. Make an Arraylist to store modlist                       ✅

2a. configure maven for this project                            ✅

3. sort?
    ?. i have no idea how they sort the mods rn
    kahns algorithgm to sort (partial pair?)
    ?. Make a HashMap to index mod so sorting is faster (but y?) 
*/ 
