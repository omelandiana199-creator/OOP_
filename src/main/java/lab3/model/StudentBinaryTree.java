package lab3.model;

import java.util.Objects;
import java.util.function.Consumer;

// ЛР 8: Структура бінарного дерева пошуку
public class StudentBinaryTree {
    private static class Node {
        final Student student;
        Node left;
        Node right;

        Node(Student student) {
            this.student = student;
        }
    }

    private Node root;

    // Вставка на основі середнього балу
    public void insert(Student student) {
        Objects.requireNonNull(student, "Студент не може бути null");
        root = insertRecursive(root, student);
    }

    private Node insertRecursive(Node current, Student student) {
        if (current == null) {
            return new Node(student);
        }

        int gradeComparison = Double.compare(student.getAverageGrade(), current.student.getAverageGrade());
        if (gradeComparison == 0) {
            gradeComparison = student.getId().compareTo(current.student.getId());
        }

        if (gradeComparison < 0) {
            current.left = insertRecursive(current.left, student);
        } else if (gradeComparison > 0) {
            current.right = insertRecursive(current.right, student);
        }
        return current;
    }

    // Обхід In-Order (від найменшого балу до найбільшого)
    public void inOrderTraversal(Consumer<Student> action) {
        Objects.requireNonNull(action, "Дія (action) не може бути null");
        inOrderRecursive(root, action);
    }

    private void inOrderRecursive(Node node, Consumer<Student> action) {
        if (node != null) {
            inOrderRecursive(node.left, action);
            action.accept(node.student);
            inOrderRecursive(node.right, action);
        }
    }
}
