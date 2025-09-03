package pt.isec.pa.chess.ui.gui;

import javafx.scene.media.AudioClip;

import java.io.File;
import java.util.*;

public class SoundManager {
    private static final Map<String, AudioClip> cache = new HashMap<>();
    private static boolean enabled = true;
    private static String currentLang = "en"; // idioma por defeito

    public static void setEnabled(boolean state) {
        enabled = state;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static void setLanguage(String lang) {
        if (!lang.equals("en") && !lang.equals("br"))
            throw new IllegalArgumentException("Idioma inválido: " + lang);
        currentLang = lang;
        cache.clear(); // limpa cache para recarregar sons na nova língua
        System.out.println("Idioma de áudio: " + lang.toUpperCase());
    }

    public static String getLanguage() {
        return currentLang;
    }

    private static void playClip(String filename) {
        if (!enabled) return;

        try {
            String pathPrefix = System.getProperty("user.dir") + "/src/pt/isec/pa/chess/ui/res/sounds/" + currentLang + "/";

            String fileToPlay = filename;

            // aplica prefixo br_ se idioma for português
            if (currentLang.equals("br"))
                fileToPlay = "br_" + filename;

            File file = new File(pathPrefix + fileToPlay);

            if (!file.exists()) {
                System.err.println("Ficheiro não encontrado: " + file.getAbsolutePath());
                return;
            }

            AudioClip clip = cache.computeIfAbsent(fileToPlay, f -> new AudioClip(file.toURI().toString()));
            clip.play();
            System.out.println("A tocar: " + file.getAbsolutePath());

        } catch (Exception e) {
            System.err.println("Erro ao tocar som: " + filename + " -> " + e.getMessage());
        }
    }


    public static void playWords(String... words) {
        if (!enabled) return;

        new Thread(() -> {
            for (String word : words) {
                playClip(word + ".mp3");
                try {
                    Thread.sleep(600);
                } catch (InterruptedException ignored) {}
            }
        }).start();
    }

    public static void playMoveDescription(String piece, String from, String to, boolean capture, boolean check) {
        List<String> sequence = new ArrayList<>();
        sequence.add(piece.toLowerCase());
        sequence.add(from.substring(0, 1).toLowerCase());
        sequence.add(from.substring(1));
        sequence.add(to.substring(0, 1).toLowerCase());
        sequence.add(to.substring(1));
        if (capture) sequence.add("capture");
        if (check) sequence.add("check");

        playWords(sequence.toArray(new String[0]));
    }
}
