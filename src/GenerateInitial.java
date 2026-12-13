void createSampleData(Path path) throws IOException {
    Files.createDirectories(path.getParent());
    Student[] students = {
            // 1 курс, поступление 2026, оценок ещё нет
            new Student("Хасанов",   "Рустам",  "Фаритович",  "05-601", new double[]{}, true,  "+79001111111", "khasanov@kpfu.ru"),
            new Student("Смирнова",  "Дарья",   "Ивановна",   "05-601", new double[]{}, false, "+79002222222", "smirnova@kpfu.ru"),
            new Student("Петров",    "Иван",    "Сергеевич",  "05-602", new double[]{}, true,  "+79003333333", "petrov@kpfu.ru"),
            new Student("Кузнецова", "Алина",   "Павловна",   "05-602", new double[]{}, false, "+79004444444", "kuznetsova@kpfu.ru"),
            // 2 курс, поступление 2025, по 2 оценки
            new Student("Иванов",    "Алексей", "Петрович",   "05-501", new double[]{4.5, 4.7}, true,  "+79005555555", "ivanov@kpfu.ru"),
            new Student("Петрова",   "Мария",   "Сергеевна",  "05-502", new double[]{4.8, 4.9}, false, "+79006666666", "petrova@kpfu.ru"),
            new Student("Сидоров",   "Дмитрий", "Андреевич",  "05-501", new double[]{3.2, 2.3}, true,  "+79007777777", "sidorov@kpfu.ru"),
            // 3 курс, поступление 2024, по 4 оценки
            new Student("Морозов",   "Николай", "Игоревич",   "05-401", new double[]{4.2, 4.3, 4.1, 4.5},       true,  "+79008888888", "morozov@kpfu.ru"),
            new Student("Новикова",  "Анна",    "Дмитриевна", "05-402", new double[]{3.8, 3.9, 3.7, 2.4},       false, "+79009999999", "novikova@kpfu.ru"),
            // 4 курс, поступление 2023, по 6 оценок
            new Student("Волков",    "Сергей",  "Павлович",   "05-301", new double[]{2.0, 2.2, 2.1, 2.3, 2.4, 2.1},          true,  "+79001010101", "volkov@kpfu.ru"),
            new Student("Лебедева",  "Ольга",   "Михайловна", "05-302", new double[]{4.9, 5.0, 4.9, 5.0, 4.8, 5.0},          false, "+79001212121", "lebedeva@kpfu.ru"),
    };
    writeAll(path, students);
    System.out.println("Создано студентов: " + students.length);
}

// Записать массив студентов целиком.
void writeAll(Path path, Student[] students) throws IOException {
    try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(path))) {
        out.writeInt(students.length);
        for (Student s : students) StudentFile.writeStudent(out, s);
    }
}

void main() {
    try {
        var studentsPath = Path.of("data", "students.bin");
        createSampleData(studentsPath);
        StudentFile.printAll(studentsPath, System.out);
    } catch (IOException e) {
        System.err.println("Ошибка: " + e.getMessage());
    }
}