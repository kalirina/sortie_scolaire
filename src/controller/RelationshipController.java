package controller;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;

import java.util.List;
import java.io.IOException;
import java.util.Map;
import java.util.HashMap;

import model.Student;
import model.Relation;
import view.StudentNode;
import view.RelationEdge;

public class RelationshipController {
    @FXML
    private Pane graphPane;

    private List<Student> students;
    private static final double PI = Math.PI;
    private Student selectedStudent = null;
    private final Map<Character, StudentNode> studentNodes = new HashMap<>();

    @FXML
    private void initialize(){
        students = MainApp.config.getStudents();
        graphPane.widthProperty().addListener((observable, oldValue, newValue) -> generateGraph());


        graphPane.heightProperty().addListener((observable, oldValue, newValue) -> generateGraph());

        System.out.println("RelationshipController initialized");
    }

    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/home.fxml");
    }

    @FXML
    private void handleConfirm() throws IOException{
        MainApp.switchScene("/ressources/fxml/preferences.fxml");
    }

    private StudentNode createStudentNode(Student student){
        StudentNode node = new StudentNode(student, getStudentRadius());
        node.setOnMouseClicked(event->handleStudentClick(student));
        node.setSelected(student == selectedStudent);
        return node;
    }

    private void drawRelation(Relation relation){
        StudentNode first = studentNodes.get(relation.getFirstStudentId());
        StudentNode second = studentNodes.get(relation.getSecondStudentId());

        double radius = getStudentRadius();
        double startX = first.getLayoutX() + radius;
        double startY = first.getLayoutY() + radius;
        double endX = second.getLayoutX() + radius;
        double endY = second.getLayoutY() + radius;

        RelationEdge edge = new RelationEdge(relation, startX, startY, endX, endY);

        edge.setOnMouseClicked(event->removeRelation(edge));
        graphPane.getChildren().add(0, edge);
    }

    private void generateGraph() {
        graphPane.getChildren().clear();
        studentNodes.clear();

        double studentRadius = getStudentRadius();

        double width = graphPane.getWidth();
        double height = graphPane.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        double centerX = width/2;

        double centerY = height/2;
        double radius = Math.max(0, Math.min(width, height) / 2 - studentRadius - 20);

        int n = this.students.size();

        double radiusX = radius;
        double radiusY = radius;

        if (n >= 14) {
            double stretch = 1.0 + (n - 13) / 13.0;
            radiusX = Math.min(radius * stretch, width / 2 - studentRadius - 20);
        }

        double[] angles = calculerAngles(radiusX, radiusY, n);

        for (int i=0; i<n; i++){

            double teta = angles[i];
            double x = centerX + radiusX * Math.cos(teta);
            double y = centerY + radiusY * Math.sin(teta);

            if (n==1) {
                x = centerX;
                y = centerY;
            }

            Student student = students.get(i);
            StudentNode node = createStudentNode(student);
            studentNodes.put(student.getId(), node);

            node.setLayoutX(x - studentRadius);
            node.setLayoutY(y - studentRadius);

            graphPane.getChildren().add(node);
        }
        for (Relation relation : MainApp.config.getRelations()) {
            drawRelation(relation);
        }
    }
    private double getStudentRadius() {
        int n = students.size();
        if (n >= 20) { return 15; }
        if (n >= 14) { return 18; }
        return 20;
    }

    private double[] calculerAngles(double radiusX, double radiusY, int n) { // возврат массива из n углов
        int segments = 1000;
        double[] distances = new double[segments+1];
        double[] angles = new double[n];

        double pas = 2*PI/segments;

        double previousX = 0;
        double previousY = -radiusY;

        distances[0] = 0;

        for (int i=1; i<=segments; i++) {
            double teta = (i*pas) - (PI/2);

            double x = radiusX * Math.cos(teta);
            double y = radiusY * Math.sin(teta);

            double distance = Math.hypot(x-previousX, y-previousY);

            distances[i] = distances[i-1] + distance;

            previousX = x;
            previousY = y;
        }
        double perimeter = distances[segments];
        double spacing = perimeter / n;

        // Recherche des angles
        int j = 0;

        for (int i = 0; i < n; i++) {

            double target = i * spacing;
            while (j<segments && distances[j] < target) {
                j++;
            }
            angles[i] = (j*pas) - (PI/2);
        }
        return angles;
    }

    private void handleStudentClick(Student student) {
        if (selectedStudent == null) {
            selectStudent(student);
        } else if (selectedStudent == student) {
            deselectStudent();
        } else {
            char p1 = selectedStudent.getId();
            char p2 = student.getId();
            if (MainApp.config.newRelation(p1, p2)) {
                drawRelation(new Relation(p1, p2));
                System.out.println("Relation ajoutée : " + p1 + " - " + p2);
            } else {
                System.out.println("Relation refusée");
            }
            printRelations();
            deselectStudent();
        }
    }

    private void selectStudent(Student student){
        selectedStudent = student;
        studentNodes.get(student.getId()).setSelected(true);
    }

    private void deselectStudent(){
        if (selectedStudent == null){
            return;
        }
        studentNodes.get(selectedStudent.getId()).setSelected(false);
        selectedStudent = null;
    }

    private void removeRelation(RelationEdge edge){
        Relation relation = edge.getRelation();

        char p1 = relation.getFirstStudentId();
        char p2 = relation.getSecondStudentId();

        if (MainApp.config.removeRelation(p1, p2)){
            graphPane.getChildren().remove(edge);
            System.out.println("Relation supprimée : " + p1 + " - " + p2);
        } else {
            System.out.println("Suppression refusée");
        }
        printRelations();
    }

    private void printRelations() {
        System.out.println("Relations actuelles :");

        for (Relation relation : MainApp.config.getRelations()) {
            System.out.println(relation.getFirstStudentId() + " - " + relation.getSecondStudentId());
        }

        System.out.println("Nombre de relations : " + MainApp.config.getRelations().size());
    }

}
