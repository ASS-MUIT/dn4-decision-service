package us.dit.muit.hsa.neurologicalassessment.entities;

/**
 * Contexto del paciente utilizado en las decisiones DMN.
 * Contiene información demográfica y clínica relevante.
 */
public class PatientContext {

    private Integer age; // Edad del paciente (usada en StratifyTherapy para diferenciar tratamientos)

    // Constructores
    public PatientContext() {
    }

    public PatientContext(Integer age) {
        this.age = age;
    }

    // Getters y Setters
    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    @Override
    public String toString() {
        return "PatientContext{" +
                "age=" + age +
                '}';
    }
}