public class StringSet {
    private final HashTable<Boolean> table = new HashTable<>();

    public void add(String s) {
        table.put(s, Boolean.TRUE);
    }

    public boolean contains(String s) {
        return table.contains(s);
    }

    public int size() {
        return table.size();
    }
}
