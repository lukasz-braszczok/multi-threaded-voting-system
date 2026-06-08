package com.voting.client;

import com.voting.model.Message;
import com.voting.model.Type;
import com.voting.model.Poll;
import com.voting.model.User;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Primary rich Desktop Interface application driven via JavaFX GUI subsystems.
 * Isolates presentation layout layers and maps inputs into network transactions via MVC models.
 */
public class VotingClientFX extends Application {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Stage stage;
    private User loggedInUser;

    /**
     * Starts up network links and initializes top structural visual containers.
     */
    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        primaryStage.setTitle("Distributed Network Polling System");

        try {
            socket = new Socket("localhost", 12345);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (Exception e) {
            showErrorAlert("System Connection Failure", "Target application server network offline on port 12345.");
            return;
        }

        showLoginScreen();
    }

    /**
     * Displays authentication controls mapping user actions to network calls.
     */
    private void showLoginScreen() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        TextField loginField = new TextField();
        loginField.setPromptText("Username credential");
        PasswordField passField = new PasswordField();
        passField.setPromptText("Password credential");

        Button loginBtn = new Button("Secure Login");
        Button registerBtn = new Button("Create Account");

        loginBtn.setOnAction(e -> {
            try {
                out.writeObject(new Message(Type.LOGIN, new String[]{loginField.getText(), passField.getText()}));
                Message resp = (Message) in.readObject();
                if (resp.getType() == Type.LOGIN_SUCCESS) {
                    loggedInUser = (User) resp.getData();
                    // Conditional view partitioning based on authorization roles
                    if (loggedInUser.isAdmin()) {
                        showAdminDashboard();
                    } else {
                        showUserDashboard();
                    }
                } else {
                    showErrorAlert("Authentication Rejected", "Credentials invalid. Check username and password entries.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        registerBtn.setOnAction(e -> {
            try {
                out.writeObject(new Message(Type.REGISTER, new String[]{loginField.getText(), passField.getText()}));
                Message resp = (Message) in.readObject();
                if (resp.getType() == Type.REGISTER_SUCCESS) {
                    showSuccessAlert("Account Registered", "Credentials successfully saved. You can log in now.");
                } else {
                    showErrorAlert("Registration Failure", "Selected identity block already claimed in system schema.");
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        root.getChildren().addAll(new Label("Distributed Polling Engine Gateway"), loginField, passField, loginBtn, registerBtn);
        stage.setScene(new Scene(root, 380, 260));
        stage.show();
    }

    /**
     * Shows the voting console interface for standard voters.
     */
    private void showUserDashboard() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Logged in security token: " + loggedInUser.getLogin());
        ListView<Poll> pollListView = new ListView<>();
        Button voteBtn = new Button("Vote on Selected Item");
        Button viewResultsBtn = new Button("Monitor Real-Time Statistics");

        loadPolls(pollListView);

        voteBtn.setOnAction(e -> {
            Poll selected = pollListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                showVotingDialog(selected, pollListView);
            }
        });

        viewResultsBtn.setOnAction(e -> showResultsScreen());

        root.getChildren().addAll(welcomeLabel, new Label("Active System Surveys:"), pollListView, voteBtn, viewResultsBtn);
        stage.setScene(new Scene(root, 480, 420));
    }

    /**
     * Shows the administrative view providing complete CRUD control panels over items.
     */
    private void showAdminDashboard() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        Label welcomeLabel = new Label("ADMIN CLEARANCE SCOPE ACTIVE: " + loggedInUser.getLogin());
        ListView<Poll> pollListView = new ListView<>();
        loadPolls(pollListView);

        TextField questionField = new TextField();
        questionField.setPromptText("Poll Question context");
        TextField optionsField = new TextField();
        optionsField.setPromptText("Choices array (Comma separated values: e.g. High,Med,Low)");

        Button addBtn = new Button("Create Survey");
        Button deleteBtn = new Button("Purge Selected");
        Button viewResultsBtn = new Button("Monitor Statistics");

        addBtn.setOnAction(e -> {
            try {
                String question = questionField.getText();
                List<String> options = Arrays.asList(optionsField.getText().split(","));
                out.writeObject(new Message(Type.ADD_POLL, new Object[]{question, options}));
                Message resp = (Message) in.readObject();
                if (resp.getType() == Type.ADMIN_SUCCESS) {
                    loadPolls(pollListView);
                    questionField.clear();
                    optionsField.clear();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        deleteBtn.setOnAction(e -> {
            Poll selected = pollListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    out.writeObject(new Message(Type.DELETE_POLL, selected.getId()));
                    Message resp = (Message) in.readObject();
                    if (resp.getType() == Type.ADMIN_SUCCESS) loadPolls(pollListView);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        viewResultsBtn.setOnAction(e -> showResultsScreen());

        root.getChildren().addAll(welcomeLabel, pollListView, questionField, optionsField, addBtn, deleteBtn, viewResultsBtn);
        stage.setScene(new Scene(root, 520, 520));
    }

    /**
     * Synchronizes and updates items inside list container elements.
     */
    @SuppressWarnings("unchecked")
    private void loadPolls(ListView<Poll> listView) {
        try {
            out.writeObject(new Message(Type.GET_POLLS, null));
            Message resp = (Message) in.readObject();
            List<Poll> polls = (List<Poll>) resp.getData();
            listView.getItems().setAll(polls);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Builds and opens modal windows to submit dynamic answers selection data securely.
     */
    private void showVotingDialog(Poll poll, ListView<Poll> parentList) {
        Stage dialog = new Stage();
        VBox layout = new VBox(10);
        layout.setPadding(new Insets(20));

        Label qLabel = new Label(poll.getQuestion());
        ToggleGroup group = new ToggleGroup();

        for (String opt : poll.getOptions()) {
            RadioButton rb = new RadioButton(opt);
            rb.setToggleGroup(group);
            layout.getChildren().add(rb);
        }

        Button submitBtn = new Button("Submit Secure Vote");
        submitBtn.setOnAction(e -> {
            RadioButton selectedRb = (RadioButton) group.getSelectedToggle();
            if (selectedRb != null) {
                try {
                    String payload = poll.getId() + ":" + selectedRb.getText();
                    out.writeObject(new Message(Type.VOTE, payload));
                    Message resp = (Message) in.readObject();
                    if (resp.getType() == Type.VOTE_SUCCESS) {
                        showSuccessAlert("Transaction Verified", "Your vote was registered in the database.");
                        dialog.close();
                    } else {
                        showErrorAlert("Transaction Aborted", "Double voting detected. Integrity constraints rejected this entity.");
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        layout.getChildren().add(0, qLabel);
        layout.getChildren().add(submitBtn);
        dialog.setScene(new Scene(layout, 320, 260));
        dialog.show();
    }

    /**
     * Draws dynamic analytical charts by polling relational values from backend engines.
     */
    @SuppressWarnings("unchecked")
    private void showResultsScreen() {
        VBox root = new VBox(10);
        root.setPadding(new Insets(20));

        ComboBox<Poll> combo = new ComboBox<>();
        try {
            out.writeObject(new Message(Type.GET_POLLS, null));
            List<Poll> polls = (List<Poll>) ((Message) in.readObject()).getData();
            combo.getItems().addAll(polls);
        } catch (Exception e) {
            e.printStackTrace();
        }

        VBox chartBox = new VBox();
        combo.setOnAction(e -> {
            Poll selected = combo.getValue();
            if (selected != null) {
                chartBox.getChildren().clear();
                try {
                    out.writeObject(new Message(Type.GET_RESULTS, selected.getId()));
                    Map<String, Integer> results = (Map<String, Integer>) ((Message) in.readObject()).getData();

                    CategoryAxis xAxis = new CategoryAxis();
                    NumberAxis yAxis = new NumberAxis();
                    yAxis.setLabel("Aggregated Total Counts");
                    BarChart<String, Number> chart = new BarChart<>(xAxis, yAxis);
                    chart.setTitle(selected.getQuestion());

                    XYChart.Series<String, Number> series = new XYChart.Series<>();
                    series.setName("Database Active Tallies");
                    for (Map.Entry<String, Integer> entry : results.entrySet()) {
                        series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
                    }
                    chart.getData().add(series);
                    chartBox.getChildren().add(chart);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });

        Button backBtn = new Button("Return to Workspace");
        backBtn.setOnAction(e -> {
            if (loggedInUser.isAdmin()) showAdminDashboard();
            else showUserDashboard();
        });

        root.getChildren().addAll(new Label("Select Target Survey:"), combo, chartBox, backBtn);
        stage.setScene(new Scene(root, 620, 620));
    }

    /**
     * Resource disposal routines ensuring sockets disconnect properly upon app closing.
     */
    @Override
    public void stop() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void showErrorAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showSuccessAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}