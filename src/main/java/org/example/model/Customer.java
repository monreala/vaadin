package org.example.model;

import java.util.Objects;

/**
 * A rental customer.
 * <p>
 * Serialized form in the file database:
 * {@code CUSTOMER;<id>;<fullName>;<age>;<drivingExperienceYears>}
 */
public class Customer {

    private Integer id;
    private String fullName;
    private int age;
    private int drivingExperienceYears;

    public Customer() {
    }

    public Customer(Integer id, String fullName, int age, int drivingExperienceYears) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.drivingExperienceYears = drivingExperienceYears;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public int getDrivingExperienceYears() {
        return drivingExperienceYears;
    }

    public void setDrivingExperienceYears(int drivingExperienceYears) {
        this.drivingExperienceYears = drivingExperienceYears;
    }

    /** Returns a defensive copy — used by the presenter so grid edits don't leak into the store. */
    public Customer copy() {
        return new Customer(id, fullName, age, drivingExperienceYears);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Customer other)) return false;
        return Objects.equals(id, other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public String toString() {
        return fullName + " (#" + id + ")";
    }
}
