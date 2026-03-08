package pro1;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class Main {

    public static void main(String[] args) {
        String userDir = System.getProperty("user.dir");
        Path inputDir = Paths.get(userDir, "input");
        Path outputDir = Paths.get(userDir, "output");

        // Vytvoření složky output pokud neexistuje
        try {
            if (!Files.exists(outputDir)) {
                Files.createDirectories(outputDir);
            }
        } catch (IOException e) {
            System.err.println("Chyba při vytváření složky output: " + e.getMessage());
            return;
        }

        // Projde všechy soubory ve složce input
        try (Stream<Path> paths = Files.list(inputDir)) {
            paths.filter(Files::isRegularFile)
                    .filter(p -> p.toString().toLowerCase().endsWith(".csv"))
                    .forEach(Main::zpracujSoubor);
        } catch (IOException e) {
            System.err.println("Nepodařilo se načíst složku input: " + e.getMessage());
        }
    }

    private static void zpracujSoubor(Path vstupniCesta) {
        String nazevSouboru = vstupniCesta.getFileName().toString();
        Path vystupniCesta = Paths.get(System.getProperty("user.dir"), "output", nazevSouboru);

        try {
            List<String> radkyZeSouboru = Files.readAllLines(vstupniCesta);
            List<String> vysledneRadky = new ArrayList<>();

            for (String radek : radkyZeSouboru) {
                // Přeskočit prázdné řádky
                if (radek.trim().isEmpty()) {
                    continue;
                }

                // Rozdělit řádek podle středníku nebo dvojtečky
                String[] cast = radek.split("[;:]");
                if (cast.length >= 2) {
                    String jmeno = cast[0].trim();
                    String priklad = cast[1].trim();

                    // Použijeme metodu pro výpočet zlomků
                    Fraction vyslednyZlomek = Fraction.parse(priklad);

                    // Spojíme zpět dohromady oddělené čárkou podle refOutput
                    String vyslednyRadek = jmeno + "," + vyslednyZlomek.toString();
                    vysledneRadky.add(vyslednyRadek);
                }
            }

            // Zapsání do složky output
            Files.write(vystupniCesta, vysledneRadky);
            System.out.println("Zpracováno: " + nazevSouboru);

        } catch (IOException e) {
            System.err.println("Chyba u souboru " + nazevSouboru + ": " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Chyba při výpočtu v souboru " + nazevSouboru + " na řádku: " + e.getMessage());
        }
    }
}