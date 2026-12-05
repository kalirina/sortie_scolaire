package controller;

import javafx.fxml.FXML;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.Circle;
import javafx.scene.control.Label;
import part_1.Student;
import java.util.List;
import java.io.IOException;

public class RelationshipController {
    @FXML
    private Pane graphPane;

    private List<Student> students;
    private static final double PI = Math.PI;

    @FXML
    private void initialize(){
        students = MainApp.config.get_students();
        graphPane.widthProperty().addListener((observable, oldValue, newValue) -> generateGraph());


        graphPane.heightProperty().addListener((observable, oldValue, newValue) -> generateGraph());

        System.out.println("RelationshipController initialized");
    }

    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/home.fxml");
    }

    private StackPane createStudentNode(Student student){
        Circle circle = new Circle(getStudentRadius());
        circle.getStyleClass().add("student-circle");

        Label label = new Label(String.valueOf(student.get_id()));
        label.getStyleClass().add("student-label");

        StackPane node = new StackPane(circle, label);
        node.getStyleClass().add("student-node");

        return node;
    }

    private void generateGraph() {
        graphPane.getChildren().clear();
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

            StackPane node = createStudentNode(students.get(i));
            node.setLayoutX(x - studentRadius);
            node.setLayoutY(y - studentRadius);

            graphPane.getChildren().add(node);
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
}
