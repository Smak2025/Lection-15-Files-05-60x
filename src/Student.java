record Student(
        String lastName,
        String firstName,
        String middleName,
        String group,
        double[] grades,
        boolean male,
        String phone,
        String email
) {
    String fullName() {
        return lastName() + " " + firstName() + " " + middleName();
    }
}