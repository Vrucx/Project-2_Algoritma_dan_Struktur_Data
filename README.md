# Proyek 2 – Sistem Rekomendasi Pengambilan Mata Kuliah

Algoritma dan Struktur Data. Seluruh struktur data dibuat sendiri.

## Struktur
- `src/DynamicArray.java` – array dinamis
- `src/HashTable.java` – hash table (separate chaining, rehash otomatis)
- `src/StringSet.java` – himpunan String di atas HashTable
- `src/Course.java` – simpul graf (MK + daftar prasyarat langsung)
- `src/CourseGraph.java` – DAG prasyarat + DFS prasyarat yang belum lulus
- `src/Main.java` – pembacaan berkas dan logika rekomendasi
- `matakuliah.csv`, `prasyarat.csv`, `mhs_01..03.txt` – data contoh
