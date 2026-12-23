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

/**
 * Contrôleur de la configuration graphique des relations entre les étudiants.
 */
public class RelationshipController {
    @FXML
    private Pane graphPane;

    private List<Student> students;
    private static final double PI = Math.PI;
    private Student selectedStudent = null;
    private final Map<Integer, StudentNode> studentNodes = new HashMap<>();

    /**
     * Initialise le contrôleur et configure le redimensionnement du graphe.
     */
    @FXML
    private void initialize(){
        students = MainApp.config.getStudents();
        graphPane.widthProperty().addListener((observable, oldValue, newValue) -> generateGraph());
        graphPane.heightProperty().addListener((observable, oldValue, newValue) -> generateGraph());

        System.out.println("RelationshipController initialized");
    }

    /**
     * Retourne à la configuration du groupe.
     *
     * @throws IOException si la vue ne peut pas être chargée
     */
    @FXML
    private void handleBack() throws IOException {
        MainApp.switchScene("/ressources/fxml/personalization.fxml");
    }

    /**
     * Valide les relations et ouvre la configuration des préférences.
     *
     * @throws IOException si la vue ne peut pas être chargée
     */
    @FXML
    private void handleConfirm() throws IOException{
        MainApp.switchScene("/ressources/fxml/preferences.fxml");
    }

    /**
     * Crée un nœud graphique et configure son interaction avec l'utilisateur.
     *
     * @param student étudiant à représenter
     * @return nœud graphique de l'étudiant
     */
    private StudentNode createStudentNode(Student student){
        StudentNode node = new StudentNode(student, getStudentRadius());
        node.setOnMouseClicked(event->handleStudentClick(student));
        node.setSelected(student == selectedStudent);
        return node;
    }

    /**
     * Dessine une relation entre deux étudiants et permet sa suppression par un clic.
     *
     * @param relation relation à représenter
     */
    private void drawRelation(Relation relation) {
        StudentNode first = studentNodes.get(relation.getFirstStudentId());
        StudentNode second = studentNodes.get(relation.getSecondStudentId());

        double radius = getStudentRadius();
        double startX = first.getLayoutX() + radius;
        double startY = first.getLayoutY() + radius;
        double endX = second.getLayoutX() + radius;
        double endY = second.getLayoutY() + radius;

        int difference = Math.abs(relation.getFirstStudentId() - relation.getSecondStudentId());
        int circularDistance = Math.min(difference, students.size() - difference);

        RelationEdge edge = new RelationEdge(relation, startX, startY, endX, endY, graphPane.getWidth() / 2, graphPane.getHeight() / 2, circularDistance);

        edge.setOnMouseClicked(event -> removeRelation(edge));
        graphPane.getChildren().add(0, edge);
    }

    /**
     * Génère le graphe et répartit les étudiants sur une ellipse adaptée à la taille du panneau.
     */
    private void generateGraph() {
        graphPane.getChildren().clear();
        studentNodes.clear();

        double width = graphPane.getWidth();
        double height = graphPane.getHeight();
        int n = students.size();

        if (width <= 0 || height <= 0 || n == 0) {
            return;
        }

        double studentRadius = getStudentRadius();

        double centerX = width / 2;
        double centerY = height / 2;

        double radiusX = Math.max(0, width / 2 - studentRadius - 40);
        double radiusY = Math.max(0, height / 2 - studentRadius - 30);

        double stretch = Math.max(0, Math.min(1, (n - 7) / 19.0));
        double radius = Math.min(radiusX, radiusY);

        radiusX = radius + (radiusX - radius) * stretch;
        radiusY = radius;

        double[] angles = calculerAngles(radiusX, radiusY, n);

        for (int i = 0; i < n; i++) {

            double teta = angles[i];
            double x = centerX + radiusX * Math.cos(teta);
            double y = centerY + radiusY * Math.sin(teta);

            if (n == 1) {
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

    /**
     * Calcule le rayon des nœuds selon la taille du graphe et le nombre d'étudiants.
     *
     * @return rayon de référence d'un nœud en pixels
     */
    private double getStudentRadius() {
        int n = students.size();

        double width = graphPane.getWidth();
        double height = graphPane.getHeight();
        double size = Math.min(width, height);

        double radius = size / (Math.sqrt(Math.max(8, n)) * 4);

        return Math.max(10, Math.min(30, radius));
    }

    /**
     * Calcule les angles permettant une répartition approximativement uniforme des étudiants le long de l'ellipse.
     *
     * @param radiusX rayon horizontal de l'ellipse
     * @param radiusY rayon vertical de l'ellipse
     * @param n nombre d'étudiants à répartir
     * @return tableau des n angles en radians
     */
    private double[] calculerAngles(double radiusX, double radiusY, int n) {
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

    /**
     * Gère la sélection, la désélection et la création d'une relation entre deux étudiants.
     *
     * @param student étudiant sur lequel l'utilisateur a cliqué
     */
    private void handleStudentClick(Student student) {
        if (selectedStudent == null) {
            selectStudent(student);
        } else if (selectedStudent == student) {
            deselectStudent();
        } else {
            int p1 = selectedStudent.getId();
            int p2 = student.getId();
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

    /**
     * Sélectionne un étudiant et met à jour son état visuel.
     *
     * @param student étudiant à sélectionner
     */
    private void selectStudent(Student student){
        selectedStudent = student;
        studentNodes.get(student.getId()).setSelected(true);
    }

    /**
     * Désélectionne l'étudiant actuellement sélectionné et réinitialise son état visuel.
     */
    private void deselectStudent(){
        if (selectedStudent == null){
            return;
        }
        studentNodes.get(selectedStudent.getId()).setSelected(false);
        selectedStudent = null;
    }

    /**
     * Supprime une relation de la configuration et du graphe.
     *
     * @param edge représentation graphique de la relation à supprimer
     */
    private void removeRelation(RelationEdge edge){
        Relation relation = edge.getRelation();

        int p1 = relation.getFirstStudentId();
        int p2 = relation.getSecondStudentId();

        if (MainApp.config.removeRelation(p1, p2)){
            graphPane.getChildren().remove(edge);
            System.out.println("Relation supprimée : " + p1 + " - " + p2);
        } else {
            System.out.println("Suppression refusée");
        }
        printRelations();
    }

    /**
     * Affiche les relations actuelles et leur nombre dans la console à des fins de débogage.
     */
    private void printRelations() {
        System.out.println("Relations actuelles :");

        for (Relation relation : MainApp.config.getRelations()) {
            System.out.println(relation.getFirstStudentId() + " - " + relation.getSecondStudentId());
        }

        System.out.println("Nombre de relations : " + MainApp.config.getRelations().size());
    }

}