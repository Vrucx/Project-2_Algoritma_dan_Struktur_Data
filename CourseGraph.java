public class CourseGraph {
    public static final String THESIS_CODE = "SKR";

    private final DynamicArray<Course> courses = new DynamicArray<>();
    private final HashTable<Course> index = new HashTable<>();

    public void addCourse(Course c) {
        courses.add(c);
        index.put(c.code, c);
    }

    public boolean addPrerequisite(String prerequisiteCode, String courseCode) {
        Course pre = index.get(prerequisiteCode);
        Course target = index.get(courseCode);
        if (pre == null || target == null) {
            return false;
        }
        target.prerequisites.add(pre);
        return true;
    }

    public Course find(String code) {
        return index.get(code);
    }

    public int courseCount() {
        return courses.size();
    }

    public Course courseAt(int i) {
        return courses.get(i);
    }

    public DynamicArray<Course> missingPrerequisites(Course target, StringSet passed) {
        DynamicArray<Course> result = new DynamicArray<>();
        StringSet visited = new StringSet();
        for (int i = 0; i < target.prerequisites.size(); i++) {
            dfs(target.prerequisites.get(i), passed, visited, result);
        }
        return result;
    }

    private void dfs(Course c, StringSet passed, StringSet visited, DynamicArray<Course> out) {
        if (passed.contains(c.code) || visited.contains(c.code)) {
            return;
        }
        visited.add(c.code);
        for (int i = 0; i < c.prerequisites.size(); i++) {
            dfs(c.prerequisites.get(i), passed, visited, out);
        }
        out.add(c);
    }
}
