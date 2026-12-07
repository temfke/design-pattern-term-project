package com.cse351.rpg.save;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Keeps the latest GameSave in a file with Java serialization. It never reads or changes what is
 * inside a save.
 * Pattern: Memento, role: Caretaker.
 */
public class SaveManager {

    private static final String SAVE_PATH = "saves/save.dat";
    private static final String TEMP_SUFFIX = ".tmp";

    private final Path path;

    /** Uses saves/save.dat in the working directory. */
    public SaveManager() {
        this(Path.of(SAVE_PATH));
    }

    public SaveManager(Path path) {
        this.path = path;
    }

    /**
     * Writes the save, replacing the old one. It writes a temporary file first, so a crash in the
     * middle does not destroy the previous save.
     */
    public void write(GameSave save) {
        Path temporary = path.resolveSibling(path.getFileName() + TEMP_SUFFIX);
        try {
            Path folder = path.toAbsolutePath().getParent();
            Files.createDirectories(folder);
            try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temporary))) {
                out.writeObject(save);
            }
            Files.move(temporary, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write the save file " + path, e);
        }
    }

    /** Reads the save. Throws IllegalStateException if it is missing or cannot be understood. */
    public GameSave read() {
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(path))) {
            return (GameSave) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new IllegalStateException("Could not read the save file " + path, e);
        }
    }

    public boolean hasSave() {
        return Files.isRegularFile(path);
    }
}
