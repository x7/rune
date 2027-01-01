package me.x7.rune.config;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Collections;

public class Folder {

    private final Path path;

    public Folder(Path path) {
        this.path = path;
    }

    private Path file(String name) {
        return path.resolve(name);
    }

    private static String bundled(String name) {
        try(InputStream in = Folder.class.getResourceAsStream("/rune/" + name)) {
            ByteArrayOutputStream ret = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            for(int len = in.read(buf); len > 0; len = in.read(buf)) {
                ret.write(buf, 0, len);
            }

            return new String(ret.toByteArray(), StandardCharsets.UTF_8);
        } catch(IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String read(String name) {
        try {
            return Files.exists(file(name)) ? new String(Files.readAllBytes(file(name)), StandardCharsets.UTF_8) : null;
        } catch(IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void write(String name, String text) {
        try {
            Files.createDirectories(path);
            Path tmp = file(name + ".tmp");
            Files.write(tmp, text.getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, file(name), StandardCopyOption.REPLACE_EXISTING);
        } catch(IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public Conf load(String name, Problems problems) {
        return load(name, bundled(name), problems);
    }

    public Conf load(String name, String defaults, Problems problems) {
        String text = read(name);
        if(text == null) {
            write(name, defaults);
            text = defaults;
        }

        try {
            Conf conf = Conf.read(name, text, problems);
            String merged = Lines.merge(text, defaults, Collections.emptyList());
            if(merged.trim().equals(text.replace("\r", "").trim())) {
                return conf;
            }

            write(name, merged);

            return Conf.read(name, merged, problems);
        } catch(BadYaml e) {
            problems.add(name, e.getLine(), e.getMessage() + ". Fix this first, until then the normal settings are used");
            return fallback(name, defaults);
        }
    }

    private static Conf fallback(String name, String defaults) {
        try {
            return Conf.read(name, defaults, new Problems());
        } catch(BadYaml e) {
            throw new IllegalStateException(e);
        }
    }
}
