package com.example.millionairequizgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Hard-coded list of multiple-choice questions organized into three
 * difficulty levels (Easy, Intermediate, and Hard).
 * <p>
 * Each game session draws 5 randomized questions per tier (15 total) and
 * shuffles the answer choice positions via {@link Question#shuffledCopy()}
 * so repeated runs remain unpredictable.
 */
public class QuestionBank {

    /**
     * Builds a randomized 15-question game ladder consisting of 5 Easy (Q1–Q5),
     * 5 Intermediate (Q6–Q10), and 5 Hard (Q11–Q15) questions with shuffled options.
     *
     * @return ordered list of 15 {@link Question} instances ready for a new session
     */
    public static List<Question> getRandomizedGameQuestions() {
        List<Question> easyPool = buildEasyPool();
        List<Question> intermediatePool = buildIntermediatePool();
        List<Question> hardPool = buildHardPool();

        Collections.shuffle(easyPool);
        Collections.shuffle(intermediatePool);
        Collections.shuffle(hardPool);

        List<Question> selected = new ArrayList<>(15);
        selected.addAll(easyPool.subList(0, 5));         // Q1 - Q5
        selected.addAll(intermediatePool.subList(0, 5)); // Q6 - Q10
        selected.addAll(hardPool.subList(0, 5));         // Q11 - Q15

        List<Question> randomizedSession = new ArrayList<>(15);
        for (Question q : selected) {
            randomizedSession.add(q.shuffledCopy());
        }
        return randomizedSession;
    }

    private static List<Question> buildEasyPool() {
        List<Question> list = new ArrayList<>();
        list.add(new Question("Which data type in Java stores true or false values?", new String[]{"int", "boolean", "char", "String"}, 1));
        list.add(new Question("How many bits are in one byte?", new String[]{"4", "8", "16", "32"}, 1));
        list.add(new Question("Which keyword is used to inherit a class in Java?", new String[]{"implements", "inherits", "extends", "super"}, 2));
        list.add(new Question("What does CPU stand for?", new String[]{"Central Process Unit", "Central Processing Unit", "Computer Personal Unit", "Central Processor Utility"}, 1));
        list.add(new Question("Which symbol starts a single-line comment in Java?", new String[]{"/* */", "#", "//", "<!--"}, 2));
        list.add(new Question("What is the capital city of the Philippines?", new String[]{"Cebu", "Davao", "Manila", "Quezon City"}, 2));
        list.add(new Question("Which planet is closest to the Sun?", new String[]{"Venus", "Mercury", "Mars", "Earth"}, 1));
        list.add(new Question("What does HTML stand for?", new String[]{"HyperText Markup Language", "HighText Machine Language", "HyperTool Multi Language", "HyperText Markdown Language"}, 0));
        list.add(new Question("Which Java keyword is used to create an object?", new String[]{"class", "new", "void", "create"}, 1));
        list.add(new Question("How many continents are there on Earth?", new String[]{"5", "6", "7", "8"}, 2));
        list.add(new Question("What is the chemical symbol for water?", new String[]{"O2", "CO2", "H2O", "NaCl"}, 2));
        list.add(new Question("Which device is primarily used to input text into a computer?", new String[]{"Monitor", "Keyboard", "Speaker", "Printer"}, 1));
        list.add(new Question("In Java, array indexing starts at which number?", new String[]{"-1", "0", "1", "2"}, 1));
        list.add(new Question("Which ocean is the largest on Earth?", new String[]{"Atlantic", "Indian", "Arctic", "Pacific"}, 3));
        list.add(new Question("What is 15 + 27?", new String[]{"32", "42", "44", "52"}, 1));
        return list;
    }

    private static List<Question> buildIntermediatePool() {
        List<Question> list = new ArrayList<>();
        list.add(new Question("What is the time complexity of binary search on a sorted array?", new String[]{"O(n)", "O(log n)", "O(n log n)", "O(1)"}, 1));
        list.add(new Question("Which Java collection guarantees no duplicate elements?", new String[]{"ArrayList", "LinkedList", "HashSet", "Vector"}, 2));
        list.add(new Question("In JavaFX, which file format defines UI layouts declaratively?", new String[]{"HTML", "FXML", "XAML", "JSON"}, 1));
        list.add(new Question("Which HTTP status code indicates 'Not Found'?", new String[]{"200", "301", "403", "404"}, 3));
        list.add(new Question("Which sorting algorithm has O(n log n) average-case time complexity?", new String[]{"Bubble Sort", "Insertion Sort", "Merge Sort", "Selection Sort"}, 2));
        list.add(new Question("Which Philippine hero wrote 'Noli Me Tangere'?", new String[]{"Andres Bonifacio", "Jose Rizal", "Emilio Aguinaldo", "Apolinario Mabini"}, 1));
        list.add(new Question("What is the powerhouse of the cell?", new String[]{"Nucleus", "Ribosome", "Mitochondria", "Golgi Body"}, 2));
        list.add(new Question("Which gas makes up roughly 78% of Earth's atmosphere?", new String[]{"Oxygen", "Carbon Dioxide", "Nitrogen", "Argon"}, 2));
        list.add(new Question("In OOP, bundling data and methods together is called what?", new String[]{"Polymorphism", "Encapsulation", "Abstraction", "Inheritance"}, 1));
        list.add(new Question("Which SQL keyword is used to retrieve data from a table?", new String[]{"GET", "FETCH", "SELECT", "EXTRACT"}, 2));
        list.add(new Question("What is the longest river in the Philippines?", new String[]{"Pasig River", "Cagayan River", "Agusan River", "Pampanga River"}, 1));
        list.add(new Question("Which Java exception is thrown when dividing an integer by zero?", new String[]{"NullPointerException", "ArithmeticException", "NumberFormatException", "IllegalArgumentException"}, 1));
        list.add(new Question("How many degrees are in the interior angles of a triangle?", new String[]{"90", "180", "270", "360"}, 1));
        list.add(new Question("Which Git command downloads commits from a remote repository without merging?", new String[]{"git pull", "git fetch", "git push", "git clone"}, 1));
        list.add(new Question("What is the smallest prime number?", new String[]{"0", "1", "2", "3"}, 2));
        return list;
    }

    private static List<Question> buildHardPool() {
        List<Question> list = new ArrayList<>();
        list.add(new Question("Which design pattern ensures a class has only one instance?", new String[]{"Factory", "Observer", "Singleton", "Adapter"}, 2));
        list.add(new Question("In Java, which keyword prevents a method from being overridden?", new String[]{"static", "final", "abstract", "private"}, 1));
        list.add(new Question("What is the default initial capacity of an ArrayList in Java?", new String[]{"8", "10", "16", "32"}, 1));
        list.add(new Question("Which protocol translates domain names into IP addresses?", new String[]{"DHCP", "DNS", "ARP", "SMTP"}, 1));
        list.add(new Question("Who invented the World Wide Web in 1989?", new String[]{"Vint Cerf", "Tim Berners-Lee", "Linus Torvalds", "Dennis Ritchie"}, 1));
        list.add(new Question("Which data structure uses LIFO (Last-In, First-Out) ordering?", new String[]{"Queue", "Stack", "Heap", "Graph"}, 1));
        list.add(new Question("In Boolean algebra, what is A + A' equal to?", new String[]{"0", "1", "A", "A'"}, 1));
        list.add(new Question("Which layer of the OSI model handles IP routing?", new String[]{"Data Link", "Network", "Transport", "Session"}, 1));
        list.add(new Question("What is the worst-case time complexity of QuickSort?", new String[]{"O(n)", "O(n log n)", "O(n^2)", "O(log n)"}, 2));
        list.add(new Question("Which Java interface must a class implement to be used in a try-with-resources block?", new String[]{"Serializable", "Cloneable", "AutoCloseable", "Comparable"}, 2));
        list.add(new Question("What is the chemical symbol for Gold?", new String[]{"Go", "Gd", "Au", "Ag"}, 2));
        list.add(new Question("In relational databases, what does ACID stand for?", new String[]{"Atomicity, Consistency, Isolation, Durability", "Access, Control, Index, Data", "Atomic, Cached, Indexed, Distributed", "Automated, Consistent, Isolated, Durable"}, 0));
        list.add(new Question("Which algorithm finds the shortest path in a graph with non-negative edge weights?", new String[]{"Kruskal's", "Prim's", "Dijkstra's", "Floyd-Warshall"}, 2));
        list.add(new Question("What year was the University of the Philippines founded?", new String[]{"1898", "1901", "1908", "1912"}, 2));
        list.add(new Question("In Java, which memory area stores local primitive variables and method call frames?", new String[]{"Heap", "Stack", "Metaspace", "Method Area"}, 1));
        return list;
    }
}