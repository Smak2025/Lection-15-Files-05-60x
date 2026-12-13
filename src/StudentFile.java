import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;

public class StudentFile {

    // Записать одну запись. Подходит и для DataOutputStream, и для RandomAccessFile.
    static void writeStudent(DataOutput out, Student s) throws IOException {
        out.writeUTF(s.lastName());
        out.writeUTF(s.firstName());
        out.writeUTF(s.middleName());
        out.writeUTF(s.group());
        out.writeInt(s.grades().length);
        for (double g : s.grades()) out.writeDouble(g);
        out.writeBoolean(s.male());
        out.writeUTF(s.phone());
        out.writeUTF(s.email());
    }

    // Прочитать одну запись и собрать из неё Student.
    static Student readStudent(DataInput in) throws IOException {
        String last = in.readUTF();
        String first = in.readUTF();
        String middle = in.readUTF();
        String group = in.readUTF();
        int n = in.readInt();
        double[] grades = new double[n];
        for (int j = 0; j < n; j++) grades[j] = in.readDouble();
        boolean male = in.readBoolean();
        String phone = in.readUTF();
        String email = in.readUTF();
        return new Student(last, first, middle, group, grades, male, phone, email);
    }

    // Прочитать всех.
    static Student[] readAll(Path path) throws IOException {
        try (DataInputStream in = new DataInputStream(Files.newInputStream(path))) {
            int count = in.readInt();
            Student[] students = new Student[count];
            for (int i = 0; i < count; i++) students[i] = readStudent(in);
            return students;
        }
    }

    // Напечатать всех.
    static void printAll(Path path, OutputStream outStream) throws IOException {
        Student[] students = readAll(path);
        var out = new PrintWriter(outStream);
        out.println("Всего студентов: " + students.length);
        for (int i = 0; i < students.length; i++) {
            Student s = students[i];
            out.println((i + 1) + ": " + s.lastName() + " " + s.firstName() + " " + s.middleName()
                    + " | " + s.group() + " | семестров: " + s.grades().length
                    + " | баллы: " + Arrays.toString(s.grades()));
        }
        out.flush();
    }

    static void insert(Path path, int position, Student newStudent) throws IOException {
        int count;
        try (DataInputStream in = new DataInputStream(Files.newInputStream(path))) {
            count = in.readInt();
        }
        if (position < 0) position = 0;
        if (position > count) position = count;

        Path temp = Files.createTempFile("students-", ".bin");
        try (DataInputStream in = new DataInputStream(Files.newInputStream(path));
             DataOutputStream out = new DataOutputStream(Files.newOutputStream(temp))) {

            out.writeInt(count + 1);   // новый заголовок
            in.readInt();              // пропускаем старый

            for (int i = 0; i < count; i++) {
                if (i == position) {
                    writeStudent(out, newStudent);   // вставляем перед записью номер position
                }
                writeStudent(out, readStudent(in));  // переносим текущую запись
            }
            if (position == count) {
                writeStudent(out, newStudent);       // вставка в самый конец
            }
        }
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }

    static void addSessionGrades(Path path, double[] newGrades) throws IOException {
        int count;
        try (DataInputStream in = new DataInputStream(Files.newInputStream(path))) {
            count = in.readInt();
        }
        if (newGrades.length != count) {
            throw new IllegalArgumentException(
                    "Оценок " + newGrades.length + ", а студентов в файле " + count);
        }

        Path temp = Files.createTempFile("students-", ".bin");
        try (DataInputStream in = new DataInputStream(Files.newInputStream(path));
             DataOutputStream out = new DataOutputStream(Files.newOutputStream(temp))) {

            out.writeInt(count);   // количество студентов не меняется
            in.readInt();

            for (int i = 0; i < count; i++) {
                Student s = readStudent(in);

                double[] oldGrades = s.grades();
                double[] updated = Arrays.copyOf(oldGrades, oldGrades.length + 1);
                updated[oldGrades.length] = newGrades[i];   // i-я оценка — i-му студенту

                s = new Student(s.lastName(), s.firstName(), s.middleName(), s.group(),
                        updated, s.male(), s.phone(), s.email());
                writeStudent(out, s);
            }
        }
        Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
    }


    static int expel(Path path, double threshold) throws IOException {
        try (RandomAccessFile raf = new RandomAccessFile(path.toFile(), "rw")) {

            int count = raf.readInt();
            long writePos = raf.getFilePointer();   // сразу после заголовка
            int newCount = 0;

            for (int i = 0; i < count; i++) {
                Student s = readStudent(raf);
                double[] g = s.grades();

                // Отчисляем, если есть хоть одна оценка и последняя ниже порога.
                if (g.length > 0 && g[g.length - 1] < threshold) {
                    continue;   // не пишем, просто идём дальше
                }

                // Оставляем: переносим запись на позицию записи.
                long readPos = raf.getFilePointer();   // запоминаем, где мы сейчас
                raf.seek(writePos);                     // назад, к позиции записи
                writeStudent(raf, s);
                writePos = raf.getFilePointer();        // новая позиция записи
                raf.seek(readPos);                      // вперёд, продолжить чтение
                newCount++;
            }

            // Обновляем заголовок и обрезаем хвост.
            raf.seek(0);
            raf.writeInt(newCount);
            raf.setLength(writePos);

            return count - newCount;
        }
    }
}