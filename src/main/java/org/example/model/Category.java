package org.example.model;

/**
 * Vehicle category. Also drives some business rules (see
 * {@link org.example.service.RentalService}): premium categories require a more
 * experienced driver.
 */
public enum Category {
    ECONOMY("Economy", 0, 18),
    STANDARD("Standard", 1, 18),
    SUV("SUV", 2, 21),
    VAN("Van", 2, 21),
    LUXURY("Luxury", 3, 25);

    private final String label;
    /** Minimum driving experience (years) required to rent this category. */
    private final int minExperienceYears;
    /** Minimum customer age required to rent this category. */
    private final int minAge;

    Category(String label, int minExperienceYears, int minAge) {
        this.label = label;
        this.minExperienceYears = minExperienceYears;
        this.minAge = minAge;
    }

    public String getLabel() {
        return label;
    }

    public int getMinExperienceYears() {
        return minExperienceYears;
    }

    public int getMinAge() {
        return minAge;
    }
}
