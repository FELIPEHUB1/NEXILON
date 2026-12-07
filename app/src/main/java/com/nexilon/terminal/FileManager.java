package com.nexilon.terminal;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class FileManager {

    public List<String> listFiles(String path) {
        List<String> result = new ArrayList<>();
        File directory = new File(path);

        File[] files = directory.listFiles();

        if (files != null) {
            for (File file : files) {
                result.add(
                    file.getName() +
                    (file.isDirectory() ? "/" : "")
                );
            }
        }

        return result;
    }
}
