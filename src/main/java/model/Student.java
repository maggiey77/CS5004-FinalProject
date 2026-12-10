package model;

/** Identifies a local learner. Names are not authenticated accounts. */
public record Student(String name) {
    public Student { name = StudentRepository.validateName(name); }
}
