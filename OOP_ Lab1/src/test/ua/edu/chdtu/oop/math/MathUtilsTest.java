package ua.edu.chdtu.oop.math;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MathUtilsTest {

    // 1. Тести для sumArray
    @Test
    void sumArray_shouldReturnCorrectSum_whenArrayIsValid() {
        assertEquals(15, MathUtils.sumArray(new int[]{1, 2, 3, 4, 5}));
        assertEquals(-5, MathUtils.sumArray(new int[]{-2, -3, 0}));
        assertEquals(0, MathUtils.sumArray(new int[]{}));
    }

    @Test
    void sumArray_shouldThrowNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.sumArray(null));
    }

    // 2. Тести для calculateAverage
    @Test
    void calculateAverage_shouldHandleNullElementsInList() {
        List<Double> list = Arrays.asList(10.0, null, 30.0);
        assertEquals(20.0, MathUtils.calculateAverage(list), 0.001);
    }

    @Test
    void calculateAverage_shouldReturnZero_whenListIsEmptyOrAllNulls() {
        assertEquals(0.0, MathUtils.calculateAverage(Collections.emptyList()), 0.001);
        assertEquals(0.0, MathUtils.calculateAverage(Arrays.asList(null, null)), 0.001);
    }

    @Test
    void calculateAverage_shouldThrowNullPointerException_whenListIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.calculateAverage(null));
    }

    // 3. Тести для findMinMax
    @Test
    void findMinMax_shouldReturnCorrectBounds_whenArrayIsValid() {
        assertArrayEquals(new int[]{-2, 9}, MathUtils.findMinMax(new int[]{4, 1, 9, -2, 5}));
        assertArrayEquals(new int[]{7, 7}, MathUtils.findMinMax(new int[]{7}));
    }

    @Test
    void findMinMax_shouldThrowIllegalArgumentException_whenArrayIsEmpty() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> MathUtils.findMinMax(new int[]{})
        );
        assertEquals("Array must not be empty", exception.getMessage());
    }

    @Test
    void findMinMax_shouldThrowNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.findMinMax(null));
    }

    // 4. Тести для isPrime та filterPrimes
    @Test
    void isPrime_shouldCorrectlyIdentifyPrimeAndNonPrimeNumbers() {
        assertAll(
                () -> assertFalse(MathUtils.isPrime(-5)),
                () -> assertFalse(MathUtils.isPrime(0)),
                () -> assertFalse(MathUtils.isPrime(1)),
                () -> assertTrue(MathUtils.isPrime(2)),
                () -> assertTrue(MathUtils.isPrime(13)),
                () -> assertFalse(MathUtils.isPrime(15)),
                () -> assertFalse(MathUtils.isPrime(25))
        );
    }

    @Test
    void filterPrimes_shouldReturnOnlyPrimesAndIgnoreNulls() {
        List<Integer> input = Arrays.asList(-3, 0, 1, 2, 4, 5, 10, 13, null);
        List<Integer> expected = Arrays.asList(2, 5, 13);
        assertEquals(expected, MathUtils.filterPrimes(input));
    }

    @Test
    void filterPrimes_shouldThrowNullPointerException_whenListIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.filterPrimes(null));
    }

    // 5. Тести для factIterative та factRecursive
    @Test
    void factorial_shouldCalculateCorrectly_forValidLimits() {
        assertAll(
                () -> assertEquals(1, MathUtils.factIterative(0)),
                () -> assertEquals(1, MathUtils.factIterative(1)),
                () -> assertEquals(120, MathUtils.factIterative(5)),
                () -> assertEquals(2432902008176640000L, MathUtils.factIterative(20)),
                () -> assertEquals(1, MathUtils.factRecursive(0)),
                () -> assertEquals(1, MathUtils.factRecursive(1)),
                () -> assertEquals(120, MathUtils.factRecursive(5)),
                () -> assertEquals(2432902008176640000L, MathUtils.factRecursive(20))
        );
    }

    @Test
    void factorial_shouldThrowException_whenOutOfBounds() {
        assertAll(
                () -> assertThrows(IllegalArgumentException.class, () -> MathUtils.factIterative(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> MathUtils.factIterative(21)),
                () -> assertThrows(IllegalArgumentException.class, () -> MathUtils.factRecursive(-1)),
                () -> assertThrows(IllegalArgumentException.class, () -> MathUtils.factRecursive(21))
        );
    }

    // 6. Тести для reverseArray
    @Test
    void reverseArray_shouldReverseElementsInPlace() {
        int[] oddLength = {1, 2, 3, 4, 5};
        MathUtils.reverseArray(oddLength);
        assertArrayEquals(new int[]{5, 4, 3, 2, 1}, oddLength);

        int[] evenLength = {10, 20, 30, 40};
        MathUtils.reverseArray(evenLength);
        assertArrayEquals(new int[]{40, 30, 20, 10}, evenLength);

        int[] empty = {};
        MathUtils.reverseArray(empty);
        assertArrayEquals(new int[]{}, empty);
    }

    @Test
    void reverseArray_shouldThrowNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.reverseArray(null));
    }

    // 7. Тести для generateFibonacci
    @Test
    void generateFibonacci_shouldReturnCorrectSequence() {
        assertEquals(Collections.emptyList(), MathUtils.generateFibonacci(0));
        assertEquals(Collections.singletonList(0L), MathUtils.generateFibonacci(1));
        assertEquals(Arrays.asList(0L, 1L, 1L, 2L, 3L, 5L, 8L), MathUtils.generateFibonacci(7));
    }

    @Test
    void generateFibonacci_shouldThrowException_whenNegativeInput() {
        assertThrows(IllegalArgumentException.class, () -> MathUtils.generateFibonacci(-5));
    }

    // 8. Тести для removeDuplicates
    @Test
    void removeDuplicates_shouldPreserveOrderAndRemoveDuplicates() {
        assertArrayEquals(new int[]{3, 1, 2, 4}, MathUtils.removeDuplicates(new int[]{3, 1, 2, 1, 3, 4, 2}));
        assertArrayEquals(new int[]{}, MathUtils.removeDuplicates(new int[]{}));
    }

    @Test
    void removeDuplicates_shouldThrowNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.removeDuplicates(null));
    }

    // 9. Тести для bubbleSort
    @Test
    void bubbleSort_shouldSortArrayAndReturnSwapCount() {
        int[] unsorted = {5, 1, 4, 2, 8};
        int swaps = MathUtils.bubbleSort(unsorted);
        assertArrayEquals(new int[]{1, 2, 4, 5, 8}, unsorted);
        assertEquals(4, swaps);
    }

    @Test
    void bubbleSort_shouldReturnZeroSwaps_whenArrayIsAlreadySortedOrEmpty() {
        int[] sorted = {1, 2, 3, 4};
        assertEquals(0, MathUtils.bubbleSort(sorted));
        assertArrayEquals(new int[]{1, 2, 3, 4}, sorted);

        int[] empty = {};
        assertEquals(0, MathUtils.bubbleSort(empty));
    }

    @Test
    void bubbleSort_shouldThrowNullPointerException_whenArrayIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.bubbleSort(null));
    }

    // 10. Тести для countEvenOdd
    @Test
    void countEvenOdd_shouldCountCorrectlyAndIgnoreNulls() {
        List<Integer> list = Arrays.asList(1, 2, 3, 4, 5, null, -2, -3);
        assertArrayEquals(new int[]{3, 4}, MathUtils.countEvenOdd(list));
        assertArrayEquals(new int[]{0, 0}, MathUtils.countEvenOdd(Collections.emptyList()));
    }

    @Test
    void countEvenOdd_shouldThrowNullPointerException_whenListIsNull() {
        assertThrows(NullPointerException.class, () -> MathUtils.countEvenOdd(null));
    }
}
