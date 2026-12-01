package ru.trolsoft.ide.config.history;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Stream;

public class FileList {
    private final List<String> list = new ArrayList<>();
    private boolean enabled = true;

    public void add(String fileName) {
        if (enabled && !list.contains(fileName) && !list.contains("*" + fileName)) {
            list.add(fileName);
        }
    }

    public void remove(String fileName) {
        if (enabled) {
            list.remove(fileName);
        }
    }

    public void load(String path, boolean onlyExisted) {
        list.clear();
        try (Stream<String> lines = Files.lines(Paths.get(path).normalize(), Charset.defaultCharset())) {
            lines.forEachOrdered((String s) -> {
                list.add(Paths.get(s).normalize().toString());
            });
        } catch (NoSuchFileException ignore) {
        } catch (IOException e) {
            e.printStackTrace();
        }
        if (onlyExisted) {
            list.removeIf(s -> !new File(withoutStartStar(s)).exists());
        }
    }

    private static String withoutStartStar(String s) {
        if (s.startsWith("*")) {
            return s.substring(1);
        } else {
            return s;
        }
    }

    public void save(String path, String currentEditedFilePath) {
        try (FileWriter writer = new FileWriter(path)) {
            for (String s : list) {
                s = withoutStartStar(s);
                if (s.equals(currentEditedFilePath)) {
                    s = "*" + s;
                }
                writer.write(s);
                writer.write('\n');
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean contains(File file) {
        return list.contains(file.getAbsolutePath());
    }


    public void forEach(Consumer<String> consumer) {
        enabled = false;
        list.forEach(consumer);
        enabled = true;
    }
}
