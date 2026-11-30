import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Main {

    public static void main(String[] args) {
        if (args.length != 3) {
            System.out.println("Penggunaan: java Main <matakuliah.csv> <prasyarat.csv> <mhs_xx.txt>");
            return;
        }
        try {
            CourseGraph graph = loadCourses(args[0]);
            loadPrerequisites(args[1], graph);

            StringSet passed = new StringSet();
            String term = loadStudent(args[2], passed, graph);

            recommend(graph, passed, term);
        } catch (IOException e) {
            System.out.println("Gagal membaca berkas: " + e.getMessage());
        }
    }

    private static String clean(String line) {
        if (line == null) return null;
        if (line.length() > 0 && line.charAt(0) == '﻿') line = line.substring(1);
        return line.trim();
    }

    private static CourseGraph loadCourses(String path) throws IOException {
        CourseGraph graph = new CourseGraph();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = clean(br.readLine())) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split(";");
                if (f.length < 5) continue;
                graph.addCourse(new Course(
                        f[0].trim(), f[1].trim(),
                        Integer.parseInt(f[2].trim()),
                        Integer.parseInt(f[3].trim()),
                        f[4].trim()));
            }
        }
        return graph;
    }

    private static void loadPrerequisites(String path, CourseGraph graph) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            br.readLine();
            String line;
            while ((line = clean(br.readLine())) != null) {
                if (line.isEmpty()) continue;
                String[] f = line.split(";");
                if (f.length < 2) continue;
                if (!graph.addPrerequisite(f[0].trim(), f[1].trim())) {
                    System.out.println("Peringatan: baris prasyarat diabaikan (kode tidak dikenal): " + line);
                }
            }
        }
    }

    private static String loadStudent(String path, StringSet passed, CourseGraph graph) throws IOException {
        String term = "Ganjil";
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = clean(br.readLine())) != null) {
                if (line.isEmpty()) continue;
                int eq = line.indexOf('=');
                if (eq < 0) continue;
                String key = line.substring(0, eq).trim();
                String value = line.substring(eq + 1).trim();
                if (key.equalsIgnoreCase("semester_berikutnya")) {
                    term = value.equalsIgnoreCase("genap") ? "Genap" : "Ganjil";
                } else if (key.equalsIgnoreCase("lulus")) {
                    String[] codes = value.split(",");
                    for (int i = 0; i < codes.length; i++) {
                        String code = codes[i].trim();
                        if (code.isEmpty()) continue;
                        if (graph.find(code) == null) {
                            System.out.println("Peringatan: kode MK lulus tidak dikenal diabaikan: " + code);
                            continue;
                        }
                        passed.add(code);
                    }
                }
            }
        }
        return term;
    }

    private static void recommend(CourseGraph graph, StringSet passed, String term) {
        DynamicArray<Course> canTake = new DynamicArray<>();
        DynamicArray<String> cannotLines = new DynamicArray<>();

        DynamicArray<Course> unfinished = new DynamicArray<>();
        for (int i = 0; i < graph.courseCount(); i++) {
            Course c = graph.courseAt(i);
            if (!c.code.equals(CourseGraph.THESIS_CODE) && !passed.contains(c.code)) {
                unfinished.add(c);
            }
        }

        for (int i = 0; i < graph.courseCount(); i++) {
            Course c = graph.courseAt(i);
            if (passed.contains(c.code)) continue;

            if (c.code.equals(CourseGraph.THESIS_CODE)) {
                if (unfinished.isEmpty()) {
                    canTake.add(c);
                } else {
                    cannotLines.add(c.code + ": belum lulus semua MK wajib, sisa "
                            + unfinished.size() + " MK (" + joinCodes(unfinished) + ")");
                }
                continue;
            }

            boolean offered = c.isOfferedIn(term);
            DynamicArray<Course> missing = graph.missingPrerequisites(c, passed);

            if (offered && missing.isEmpty()) {
                canTake.add(c);
            } else {
                StringBuilder sb = new StringBuilder(c.code).append(": ");
                if (!offered) {
                    sb.append("tidak ditawarkan di semester ").append(term.toLowerCase());
                    sb.append(" (").append(c.offering.toLowerCase()).append(")");
                }
                if (!missing.isEmpty()) {
                    if (!offered) sb.append("; ");
                    sb.append("belum lulus ").append(joinCodes(missing));
                }
                cannotLines.add(sb.toString());
            }
        }

        System.out.println("Semester berikutnya: " + term);
        System.out.println();
        System.out.println("Daftar MK yang bisa diambil:");
        int totalSks = 0;
        if (canTake.isEmpty()) {
            System.out.println("(tidak ada)");
        }
        for (int i = 0; i < canTake.size(); i++) {
            Course c = canTake.get(i);
            System.out.println((i + 1) + ". " + c.code + " " + c.name + " " + c.sks + " SKS");
            totalSks += c.sks;
        }
        System.out.println("Total: " + canTake.size() + " MK, " + totalSks + " SKS");
        System.out.println();
        System.out.println("Daftar MK yang belum bisa diambil semester depan:");
        if (cannotLines.isEmpty()) {
            System.out.println("(tidak ada)");
        }
        for (int i = 0; i < cannotLines.size(); i++) {
            System.out.println(cannotLines.get(i));
        }
    }

    private static String joinCodes(DynamicArray<Course> list) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < list.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(list.get(i).code);
        }
        return sb.toString();
    }
}
