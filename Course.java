public class Course {
    public final String code;
    public final String name;
    public final int sks;
    public final int semester;
    public final String offering; // "Ganjil", "Genap", atau "Keduanya"

    // Sisi graf: this <- prerequisite (prasyarat langsung)
    public final DynamicArray<Course> prerequisites = new DynamicArray<>();

    public Course(String code, String name, int sks, int semester, String offering) {
        this.code = code;
        this.name = name;
        this.sks = sks;
        this.semester = semester;
        this.offering = offering;
    }

    public boolean isOfferedIn(String term) {
        return offering.equalsIgnoreCase("Keduanya") || offering.equalsIgnoreCase(term);
    }
}
