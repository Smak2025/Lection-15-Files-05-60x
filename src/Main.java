void main() {
    var path = Path.of("data", "students.bin");
    Student fedorova = new Student("Фёдорова", "Екатерина", "Дмитриевна", "05-603",
            new double[]{}, false, "+79001313131", "fedorova@kpfu.ru");
    try {
        StudentFile.insert(path, 4, fedorova);
        StudentFile.printAll(path, System.out);
        // Сессия прошла: одна новая оценка каждому, по порядку следования в файле.
        // Индексы соответствуют порядку после вставки Фёдоровой на позицию 4.
        double[] session = {
                4.0, 4.2, 3.9, 4.5, 4.1,   // первокурсники — их первая оценка
                4.6, 5.0, 2.2,             // 2 курс (Сидоров — низкая)
                4.7, 2.3,                  // 3 курс (Новикова — низкая)
                2.0, 4.9                   // 4 курс (Волков — низкая, Лебедева — высокая)
        };
        StudentFile.addSessionGrades(path, session);
        StudentFile.printAll(path, System.out);

        int expelled = StudentFile.expel(path, 2.5);
        System.out.println("Отчислено: " + expelled);
        StudentFile.printAll(path, System.out);
    } catch (IOException e) {
        System.err.println("Ошибка: " + e.getMessage());
    }
}