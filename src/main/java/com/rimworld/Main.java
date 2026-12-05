package com.rimworld;

import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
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

                Map<String, ModData> modsById = new HashMap<>();
                for (ModData mod : allMods) {
                    if (mod.packageId() == null || mod.packageId().isBlank()) {
                        System.out.println("Cannot index mod without a package ID: " + mod.name());
                        continue;
                    }

                    ModData previous = modsById.putIfAbsent(mod.packageId(), mod);
                    if (previous != null) {
                        throw new IllegalStateException(
                            "Duplicate package ID '" + mod.packageId() + "' found for '"
                                + previous.name() + "' and '" + mod.name() + "'"
                        );
                    }
                }

                System.out.println("Indexed " + modsById.size() + " mods by package ID.");
                System.out.println(allMods);
                System.out.println(modsById);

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
