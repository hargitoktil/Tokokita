# Aturan ProGuard/R8 untuk build release TokoKita.
# Kelas data tidak di-serialize oleh library refleksi, jadi tidak perlu aturan khusus.
-keepattributes SourceFile,LineNumberTable
