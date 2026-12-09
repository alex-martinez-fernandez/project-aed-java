package LabMouses;

/**
 * Criteria to list the mice of a population.
 * REFERENCE: reference code, A to Z.
 * BIRTH_DATE: oldest first.
 * WEIGHT: heaviest first. With the same date or weight, the mice are
 * ordered by reference code.
 */
public enum SortCriterion {
    REFERENCE, BIRTH_DATE, WEIGHT ;
}