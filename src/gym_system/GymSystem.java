package gym_system;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Locale;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * Gym Membership System built in the Sheet7_db / Sec6_db JavaFX + Oracle JDBC style.
 * Contains all 7 Scenes:
 *   1. Login Screen
 *   2. Main Dashboard
 *   3. Members Management
 *   4. Membership Plans
 *   5. Trainers Management
 *   6. Search & Filter Members
 *   7. Revenue & Summary Report
 */
public class GymSystem extends Application {

    private static final String BG_STYLE = "-fx-background-color: #f4f7fb;";
    private static final String CARD_STYLE =
            "-fx-background-color: white; -fx-border-color: #cbd5e1; "
            + "-fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 16;";
    private static final String TITLE_STYLE =
            "-fx-font-size: 20px; -fx-font-weight: bold; -fx-fill: #1e293b;";
    private static final String BTN_PRIMARY = "#2563eb";
    private static final String BTN_SUCCESS = "#16a34a";
    private static final String BTN_WARNING = "#d97706";
    private static final String BTN_DANGER = "#dc2626";
    private static final String BTN_NEUTRAL = "#475569";

    private Stage primaryStage;

    private Scene loginScene;
    private Scene dashboardScene;
    private Scene membersScene;
    private Scene plansScene;
    private Scene trainersScene;
    private Scene searchScene;
    private Scene reportScene;

    // Shared observable lists (populated from Oracle DB)
    private final ObservableList<Member> memberList = FXCollections.observableArrayList();
    private final ObservableList<Plan> planList = FXCollections.observableArrayList();
    private final ObservableList<Trainer> trainerList = FXCollections.observableArrayList();
    private final ObservableList<Member> searchList = FXCollections.observableArrayList();
    private final ObservableList<MemberReport> reportList = FXCollections.observableArrayList();

    // Session & Dashboard controls
    private Label lblWelcomeUser;
    private Label lblDashTotalMembers;
    private Label lblDashTotalRevenue;

    // Members Scene controls needing refresh on navigation
    private ComboBox<Plan> cbMemberPlan;
    private ComboBox<Trainer> cbMemberTrainer;

    // Search Scene controls needing reset/refresh on navigation
    private TextField tfSearchQuery;
    private ToggleGroup filterStatusGroup;
    private Label lblSearchCount;

    // Report Scene labels
    private Label lblMaxPrice;
    private Label lblMinPrice;
    private Label lblSumRevenue;

    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;

        loginScene = createLoginScene();
        dashboardScene = createDashboardScene();
        membersScene = createMembersScene();
        plansScene = createPlansScene();
        trainersScene = createTrainersScene();
        searchScene = createSearchScene();
        reportScene = createReportScene();

        primaryStage.setTitle("Gym Membership System - Login");
        primaryStage.setScene(loginScene);
        primaryStage.show();
    }

    // ==================== SCENE 1: LOGIN SCREEN ====================

    private Scene createLoginScene() {
        Text txtTitle = sectionTitle("Gym Membership System - Login");

        Label lblUsername = new Label("Username:");
        Label lblPassword = new Label("Password:");
        Label lblRole = new Label("Role:");

        TextField tfUsername = new TextField();
        tfUsername.setPromptText("Enter username");
        PasswordField pfPassword = new PasswordField();
        pfPassword.setPromptText("Enter password");

        ToggleGroup roleGroup = new ToggleGroup();
        RadioButton rbAdmin = new RadioButton("Admin");
        rbAdmin.setToggleGroup(roleGroup);
        rbAdmin.setSelected(true);
        RadioButton rbReceptionist = new RadioButton("Receptionist");
        rbReceptionist.setToggleGroup(roleGroup);
        HBox roleBox = new HBox(15, rbAdmin, rbReceptionist);

        Button btnLogin = styledButton("Login", BTN_PRIMARY);
        Button btnClear = styledButton("Clear", BTN_NEUTRAL);
        HBox btnBox = new HBox(10, btnLogin, btnClear);

        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(12);
        grid.setAlignment(Pos.CENTER);
        grid.setStyle(CARD_STYLE);
        grid.add(txtTitle, 0, 0, 2, 1);
        grid.add(lblUsername, 0, 1);
        grid.add(tfUsername, 1, 1);
        grid.add(lblPassword, 0, 2);
        grid.add(pfPassword, 1, 2);
        grid.add(lblRole, 0, 3);
        grid.add(roleBox, 1, 3);
        grid.add(btnBox, 1, 4);

        VBox root = new VBox(grid);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle(BG_STYLE);

        btnClear.setOnAction((ActionEvent event) -> {
            tfUsername.clear();
            pfPassword.clear();
            rbAdmin.setSelected(true);
            tfUsername.requestFocus();
        });

        pfPassword.setOnAction((ActionEvent event) -> btnLogin.fire());

        btnLogin.setOnAction((ActionEvent event) -> {
            String username = tfUsername.getText().trim();
            String password = pfPassword.getText();
            String selectedRole = selectedToggleText(roleGroup);

            if (username.isEmpty() || password.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Validation Error", "Username and password are required.");
                return;
            }

            String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
            try (Connection conn = getConnectionOrAlert()) {
                if (conn == null) {
                    return;
                }
                try (PreparedStatement pst = conn.prepareStatement(sql)) {
                    pst.setString(1, username);
                    pst.setString(2, password);
                    try (ResultSet res = pst.executeQuery()) {
                        if (res.next()) {
                            String dbRole = res.getString("role");
                            if (dbRole != null && dbRole.equalsIgnoreCase(selectedRole)) {
                                lblWelcomeUser.setText("Logged in as: " + res.getString("username") + " (" + dbRole + ")");
                                pfPassword.clear();
                                goToDashboard();
                            } else {
                                showAlert(Alert.AlertType.ERROR, "Role Mismatch",
                                        "Account role is '" + dbRole + "', not '" + selectedRole + "'.");
                            }
                        } else {
                            showAlert(Alert.AlertType.ERROR, "Login Failed", "Invalid username or password.");
                        }
                    }
                }
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        return new Scene(root, 540, 380);
    }

    // ==================== SCENE 2: MAIN DASHBOARD ====================

    private Scene createDashboardScene() {
        Text txtTitle = sectionTitle("Gym Membership System - Main Dashboard");
        lblWelcomeUser = new Label("Welcome");
        lblWelcomeUser.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

        Button btnLogout = styledButton("Logout", BTN_DANGER);
        Region topSpacer = new Region();
        HBox.setHgrow(topSpacer, Priority.ALWAYS);
        HBox topBar = new HBox(20, new VBox(4, txtTitle, lblWelcomeUser), topSpacer, btnLogout);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setMaxWidth(740);

        // Quick statistic cards (COUNT(*) and SUM(price))
        lblDashTotalMembers = new Label("0");
        lblDashTotalRevenue = new Label("0.00 EGP");
        VBox membersCard = statCard("Total Members", lblDashTotalMembers, BTN_PRIMARY);
        VBox revenueCard = statCard("Total Revenue", lblDashTotalRevenue, BTN_SUCCESS);

        Button btnRefreshStats = styledButton("Refresh Stats", BTN_NEUTRAL);
        HBox statsRow = new HBox(20, membersCard, revenueCard, btnRefreshStats);
        statsRow.setAlignment(Pos.CENTER);

        // Navigation buttons to the other scenes
        Button btnMembers = navButton("Members Management", BTN_PRIMARY);
        Button btnPlans = navButton("Membership Plans", BTN_PRIMARY);
        Button btnTrainers = navButton("Trainers Management", BTN_PRIMARY);
        Button btnSearch = navButton("Search & Filter Members", BTN_WARNING);
        Button btnReport = navButton("Revenue & Summary Report", BTN_SUCCESS);

        HBox navRow1 = new HBox(15, btnMembers, btnPlans, btnTrainers);
        navRow1.setAlignment(Pos.CENTER);
        HBox navRow2 = new HBox(15, btnSearch, btnReport);
        navRow2.setAlignment(Pos.CENTER);

        VBox navBox = new VBox(15, navRow1, navRow2);
        navBox.setAlignment(Pos.CENTER);
        navBox.setMaxWidth(740);
        navBox.setStyle(CARD_STYLE);

        VBox root = new VBox(25, topBar, statsRow, navBox);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.CENTER);
        root.setStyle(BG_STYLE);

        btnRefreshStats.setOnAction((ActionEvent event) -> refreshDashboardStats(true));
        btnMembers.setOnAction((ActionEvent event) -> goToMembers());
        btnPlans.setOnAction((ActionEvent event) -> goToPlans());
        btnTrainers.setOnAction((ActionEvent event) -> goToTrainers());
        btnSearch.setOnAction((ActionEvent event) -> goToSearch());
        btnReport.setOnAction((ActionEvent event) -> goToReport());
        btnLogout.setOnAction((ActionEvent event) -> {
            navigateTo(loginScene, "Gym Membership System - Login");
        });

        return new Scene(root, 960, 560);
    }

    private void refreshDashboardStats(boolean showConnectionAlert) {
        String countSql = "SELECT COUNT(*) FROM members";
        String sumSql = "SELECT NVL(SUM(p.price), 0) FROM members m JOIN plans p ON m.plan_id = p.plan_id";

        try (Connection conn = showConnectionAlert ? getConnectionOrAlert() : dbConn.DBConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pstCount = conn.prepareStatement(countSql);
                 ResultSet resCount = pstCount.executeQuery()) {
                if (resCount.next()) {
                    lblDashTotalMembers.setText(String.valueOf(resCount.getInt(1)));
                }
            }
            try (PreparedStatement pstSum = conn.prepareStatement(sumSql);
                 ResultSet resSum = pstSum.executeQuery()) {
                if (resSum.next()) {
                    lblDashTotalRevenue.setText(String.format(Locale.US, "%.2f EGP", resSum.getDouble(1)));
                }
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
            if (showConnectionAlert) {
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        }
    }

    // ==================== SCENE 3: MEMBERS MANAGEMENT ====================

    @SuppressWarnings("unchecked")
    private Scene createMembersScene() {
        Text txtTitle = sectionTitle("Members Management");
        Button btnBack = styledButton("Back to Dashboard", BTN_NEUTRAL);

        Label lblId = new Label("ID:");
        Label lblName = new Label("Name:");
        Label lblPhone = new Label("Phone:");
        Label lblGender = new Label("Gender:");
        Label lblPlan = new Label("Plan:");
        Label lblTrainer = new Label("Trainer:");
        Label lblStatus = new Label("Status:");

        TextField tfId = new TextField();
        TextField tfName = new TextField();
        TextField tfPhone = new TextField();

        ToggleGroup genderGroup = new ToggleGroup();
        RadioButton rbMale = new RadioButton("Male");
        rbMale.setToggleGroup(genderGroup);
        rbMale.setSelected(true);
        RadioButton rbFemale = new RadioButton("Female");
        rbFemale.setToggleGroup(genderGroup);
        HBox genderBox = new HBox(12, rbMale, rbFemale);

        cbMemberPlan = new ComboBox<>(planList);
        cbMemberPlan.setPrefWidth(200);
        cbMemberTrainer = new ComboBox<>(trainerList);
        cbMemberTrainer.setPrefWidth(200);

        ComboBox<String> cbStatus = new ComboBox<>(FXCollections.observableArrayList("Active", "Expired"));
        cbStatus.setValue("Active");
        cbStatus.setPrefWidth(200);

        Button btnAdd = styledButton("Add", BTN_SUCCESS);
        Button btnUpdate = styledButton("Update", BTN_PRIMARY);
        Button btnDelete = styledButton("Delete", BTN_DANGER);
        Button btnClear = styledButton("Clear", BTN_NEUTRAL);
        HBox btnRow1 = new HBox(10, btnAdd, btnUpdate);
        HBox btnRow2 = new HBox(10, btnDelete, btnClear);

        GridPane formPane = new GridPane();
        formPane.setHgap(10);
        formPane.setVgap(10);
        formPane.setStyle(CARD_STYLE);
        formPane.add(txtTitle, 0, 0, 2, 1);
        formPane.add(lblId, 0, 1);
        formPane.add(tfId, 1, 1);
        formPane.add(lblName, 0, 2);
        formPane.add(tfName, 1, 2);
        formPane.add(lblPhone, 0, 3);
        formPane.add(tfPhone, 1, 3);
        formPane.add(lblGender, 0, 4);
        formPane.add(genderBox, 1, 4);
        formPane.add(lblPlan, 0, 5);
        formPane.add(cbMemberPlan, 1, 5);
        formPane.add(lblTrainer, 0, 6);
        formPane.add(cbMemberTrainer, 1, 6);
        formPane.add(lblStatus, 0, 7);
        formPane.add(cbStatus, 1, 7);
        formPane.add(btnRow1, 0, 8, 2, 1);
        formPane.add(btnRow2, 0, 9, 2, 1);
        formPane.add(btnBack, 0, 10, 2, 1);

        TableView<Member> tableView = new TableView<>();
        tableView.setPrefWidth(620);
        tableView.getColumns().addAll(
                col("ID", "memberId", 55),
                col("Name", "name", 130),
                col("Phone", "phone", 105),
                col("Gender", "gender", 70),
                col("Plan ID", "planId", 65),
                col("Trainer ID", "trainerId", 75),
                col("Status", "status", 80)
        );
        tableView.setItems(memberList);

        // Populate form when selecting a row from TableView
        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                tfId.setText(String.valueOf(selected.getMemberId()));
                tfName.setText(selected.getName());
                tfPhone.setText(selected.getPhone());
                selectToggleByText(genderGroup, selected.getGender());
                selectPlanById(cbMemberPlan, selected.getPlanId());
                selectTrainerById(cbMemberTrainer, selected.getTrainerId());
                cbStatus.setValue(selected.getStatus());
            }
        });

        HBox root = new HBox(20, formPane, tableView);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle(BG_STYLE);

        btnClear.setOnAction((ActionEvent event) -> {
            tfId.clear();
            tfName.clear();
            tfPhone.clear();
            rbMale.setSelected(true);
            cbMemberPlan.setValue(null);
            cbMemberTrainer.setValue(null);
            cbStatus.setValue("Active");
            tableView.getSelectionModel().clearSelection();
        });

        btnAdd.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                String phone = tfPhone.getText().trim();
                String gender = selectedToggleText(genderGroup);
                Plan selectedPlan = cbMemberPlan.getValue();
                Trainer selectedTrainer = cbMemberTrainer.getValue();
                String status = cbStatus.getValue();

                if (name.isEmpty() || phone.isEmpty() || selectedPlan == null || selectedTrainer == null || status == null) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Please fill all fields and select Plan, Trainer, and Status.");
                    return;
                }

                String sql = "INSERT INTO members (member_id, name, phone, gender, plan_id, trainer_id, status) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        pst.setString(2, name);
                        pst.setString(3, phone);
                        pst.setString(4, gender);
                        pst.setInt(5, selectedPlan.getPlanId());
                        pst.setInt(6, selectedTrainer.getTrainerId());
                        pst.setString(7, status);

                        int rows = pst.executeUpdate();
                        if (rows == 1) {
                            System.out.println("Member inserted: " + id);
                            loadMembers();
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Member ID must be an integer.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnUpdate.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                String phone = tfPhone.getText().trim();
                String gender = selectedToggleText(genderGroup);
                Plan selectedPlan = cbMemberPlan.getValue();
                Trainer selectedTrainer = cbMemberTrainer.getValue();
                String status = cbStatus.getValue();

                if (name.isEmpty() || phone.isEmpty() || selectedPlan == null || selectedTrainer == null || status == null) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Please fill all fields and select Plan, Trainer, and Status.");
                    return;
                }

                String sql = "UPDATE members SET name = ?, phone = ?, gender = ?, plan_id = ?, trainer_id = ?, status = ? "
                        + "WHERE member_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setString(1, name);
                        pst.setString(2, phone);
                        pst.setString(3, gender);
                        pst.setInt(4, selectedPlan.getPlanId());
                        pst.setInt(5, selectedTrainer.getTrainerId());
                        pst.setString(6, status);
                        pst.setInt(7, id);

                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Member updated: " + id);
                            loadMembers();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No member found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Member ID must be an integer.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnDelete.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String sql = "DELETE FROM members WHERE member_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Member deleted: " + id);
                            loadMembers();
                            btnClear.fire();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No member found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Member ID must be an integer.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnBack.setOnAction((ActionEvent event) -> goToDashboard());

        return new Scene(root, 980, 560);
    }

    private void loadMembers() {
        memberList.clear();
        String sql = "SELECT member_id, name, phone, gender, plan_id, trainer_id, status FROM members ORDER BY member_id";
        try (Connection conn = dbConn.DBConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    memberList.add(new Member(
                            res.getInt(1),
                            res.getString(2),
                            res.getString(3),
                            res.getString(4),
                            res.getInt(5),
                            res.getInt(6),
                            res.getString(7)
                    ));
                }
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
        }
    }

    // ==================== SCENE 4: MEMBERSHIP PLANS ====================

    @SuppressWarnings("unchecked")
    private Scene createPlansScene() {
        Text txtTitle = sectionTitle("Membership Plans");
        Button btnBack = styledButton("Back to Dashboard", BTN_NEUTRAL);

        Label lblId = new Label("Plan ID:");
        Label lblName = new Label("Plan Name:");
        Label lblDuration = new Label("Duration (Months):");
        Label lblPrice = new Label("Price:");

        TextField tfId = new TextField();
        TextField tfName = new TextField();
        TextField tfDuration = new TextField();
        TextField tfPrice = new TextField();

        Button btnAdd = styledButton("Add", BTN_SUCCESS);
        Button btnUpdate = styledButton("Update", BTN_PRIMARY);
        Button btnDelete = styledButton("Delete", BTN_DANGER);
        Button btnClear = styledButton("Clear", BTN_NEUTRAL);
        HBox btnRow1 = new HBox(10, btnAdd, btnUpdate);
        HBox btnRow2 = new HBox(10, btnDelete, btnClear);

        GridPane formPane = new GridPane();
        formPane.setHgap(10);
        formPane.setVgap(10);
        formPane.setStyle(CARD_STYLE);
        formPane.add(txtTitle, 0, 0, 2, 1);
        formPane.add(lblId, 0, 1);
        formPane.add(tfId, 1, 1);
        formPane.add(lblName, 0, 2);
        formPane.add(tfName, 1, 2);
        formPane.add(lblDuration, 0, 3);
        formPane.add(tfDuration, 1, 3);
        formPane.add(lblPrice, 0, 4);
        formPane.add(tfPrice, 1, 4);
        formPane.add(btnRow1, 0, 5, 2, 1);
        formPane.add(btnRow2, 0, 6, 2, 1);
        formPane.add(btnBack, 0, 7, 2, 1);

        TableView<Plan> tableView = new TableView<>();
        tableView.setPrefWidth(480);
        tableView.getColumns().addAll(
                col("Plan ID", "planId", 80),
                col("Plan Name", "planName", 160),
                col("Duration (Months)", "durationMonths", 130),
                col("Price", "price", 100)
        );
        tableView.setItems(planList);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                tfId.setText(String.valueOf(selected.getPlanId()));
                tfName.setText(selected.getPlanName());
                tfDuration.setText(String.valueOf(selected.getDurationMonths()));
                tfPrice.setText(String.valueOf(selected.getPrice()));
            }
        });

        // Average Plan Price card (same idea as btnAvg in Sheet7_db)
        Text txtAvgTitle = new Text("Average Plan Price:");
        txtAvgTitle.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
        Button btnAvgPrice = styledButton("Avg Price", BTN_WARNING);
        Label lblAvgResult = new Label("");
        lblAvgResult.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #0f172a;");
        HBox avgBox = new HBox(10, btnAvgPrice, lblAvgResult);
        avgBox.setAlignment(Pos.CENTER_LEFT);
        VBox avgCard = new VBox(10, txtAvgTitle, avgBox);
        avgCard.setStyle(CARD_STYLE);

        VBox rightPane = new VBox(15, tableView, avgCard);
        rightPane.setAlignment(Pos.TOP_CENTER);

        HBox root = new HBox(20, formPane, rightPane);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle(BG_STYLE);

        btnClear.setOnAction((ActionEvent event) -> {
            tfId.clear();
            tfName.clear();
            tfDuration.clear();
            tfPrice.clear();
            lblAvgResult.setText("");
            tableView.getSelectionModel().clearSelection();
        });

        btnAdd.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                int duration = Integer.parseInt(tfDuration.getText().trim());
                double price = Double.parseDouble(tfPrice.getText().trim());

                if (name.isEmpty() || duration <= 0 || price < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Plan Name cannot be empty, Duration > 0, and Price >= 0.");
                    return;
                }

                String sql = "INSERT INTO plans (plan_id, plan_name, duration_months, price) VALUES (?, ?, ?, ?)";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        pst.setString(2, name);
                        pst.setInt(3, duration);
                        pst.setDouble(4, price);

                        int rows = pst.executeUpdate();
                        if (rows == 1) {
                            System.out.println("Plan inserted: " + id);
                            loadPlans();
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                        "Plan ID & Duration must be integers, and Price must be a number.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnUpdate.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                int duration = Integer.parseInt(tfDuration.getText().trim());
                double price = Double.parseDouble(tfPrice.getText().trim());

                if (name.isEmpty() || duration <= 0 || price < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Plan Name cannot be empty, Duration > 0, and Price >= 0.");
                    return;
                }

                String sql = "UPDATE plans SET plan_name = ?, duration_months = ?, price = ? WHERE plan_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setString(1, name);
                        pst.setInt(2, duration);
                        pst.setDouble(3, price);
                        pst.setInt(4, id);

                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Plan updated: " + id);
                            loadPlans();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No plan found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error",
                        "Plan ID & Duration must be integers, and Price must be a number.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnDelete.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String sql = "DELETE FROM plans WHERE plan_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Plan deleted: " + id);
                            loadPlans();
                            btnClear.fire();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No plan found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Plan ID must be an integer.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnAvgPrice.setOnAction((ActionEvent event) -> {
            String sql = "SELECT AVG(price) FROM plans";
            try (Connection conn = getConnectionOrAlert()) {
                if (conn == null) {
                    return;
                }
                try (PreparedStatement pst = conn.prepareStatement(sql);
                     ResultSet res = pst.executeQuery()) {
                    if (res.next()) {
                        double avg = res.getDouble(1);
                        lblAvgResult.setText(String.format(Locale.US, "%.2f EGP", avg));
                    }
                }
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnBack.setOnAction((ActionEvent event) -> goToDashboard());

        return new Scene(root, 960, 560);
    }

    private void loadPlans() {
        planList.clear();
        String sql = "SELECT plan_id, plan_name, duration_months, price FROM plans ORDER BY plan_id";
        try (Connection conn = dbConn.DBConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    planList.add(new Plan(
                            res.getInt(1),
                            res.getString(2),
                            res.getInt(3),
                            res.getDouble(4)
                    ));
                }
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
        }
    }

    // ==================== SCENE 5: TRAINERS MANAGEMENT ====================

    @SuppressWarnings("unchecked")
    private Scene createTrainersScene() {
        Text txtTitle = sectionTitle("Trainers Management");
        Button btnBack = styledButton("Back to Dashboard", BTN_NEUTRAL);

        Label lblId = new Label("Trainer ID:");
        Label lblName = new Label("Name:");
        Label lblPhone = new Label("Phone:");
        Label lblSpecialty = new Label("Specialty:");
        Label lblSalary = new Label("Salary:");

        TextField tfId = new TextField();
        TextField tfName = new TextField();
        TextField tfPhone = new TextField();
        TextField tfSalary = new TextField();

        ToggleGroup specialtyGroup = new ToggleGroup();
        RadioButton rbFitness = new RadioButton("Fitness");
        rbFitness.setToggleGroup(specialtyGroup);
        rbFitness.setSelected(true);
        RadioButton rbBodybuilding = new RadioButton("Bodybuilding");
        rbBodybuilding.setToggleGroup(specialtyGroup);
        RadioButton rbCardio = new RadioButton("Cardio");
        rbCardio.setToggleGroup(specialtyGroup);
        VBox specialtyBox = new VBox(6, rbFitness, rbBodybuilding, rbCardio);

        Button btnAdd = styledButton("Add", BTN_SUCCESS);
        Button btnUpdate = styledButton("Update", BTN_PRIMARY);
        Button btnDelete = styledButton("Delete", BTN_DANGER);
        Button btnClear = styledButton("Clear", BTN_NEUTRAL);
        HBox btnRow1 = new HBox(10, btnAdd, btnUpdate);
        HBox btnRow2 = new HBox(10, btnDelete, btnClear);

        GridPane formPane = new GridPane();
        formPane.setHgap(10);
        formPane.setVgap(10);
        formPane.setStyle(CARD_STYLE);
        formPane.add(txtTitle, 0, 0, 2, 1);
        formPane.add(lblId, 0, 1);
        formPane.add(tfId, 1, 1);
        formPane.add(lblName, 0, 2);
        formPane.add(tfName, 1, 2);
        formPane.add(lblPhone, 0, 3);
        formPane.add(tfPhone, 1, 3);
        formPane.add(lblSpecialty, 0, 4);
        formPane.add(specialtyBox, 1, 4);
        formPane.add(lblSalary, 0, 5);
        formPane.add(tfSalary, 1, 5);
        formPane.add(btnRow1, 0, 6, 2, 1);
        formPane.add(btnRow2, 0, 7, 2, 1);
        formPane.add(btnBack, 0, 8, 2, 1);

        TableView<Trainer> tableView = new TableView<>();
        tableView.setPrefWidth(540);
        tableView.getColumns().addAll(
                col("ID", "trainerId", 60),
                col("Name", "name", 140),
                col("Phone", "phone", 115),
                col("Specialty", "specialty", 120),
                col("Salary", "salary", 95)
        );
        tableView.setItems(trainerList);

        tableView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                tfId.setText(String.valueOf(selected.getTrainerId()));
                tfName.setText(selected.getName());
                tfPhone.setText(selected.getPhone());
                selectToggleByText(specialtyGroup, selected.getSpecialty());
                tfSalary.setText(String.valueOf(selected.getSalary()));
            }
        });

        HBox root = new HBox(20, formPane, tableView);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);
        root.setStyle(BG_STYLE);

        btnClear.setOnAction((ActionEvent event) -> {
            tfId.clear();
            tfName.clear();
            tfPhone.clear();
            rbFitness.setSelected(true);
            tfSalary.clear();
            tableView.getSelectionModel().clearSelection();
        });

        btnAdd.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                String phone = tfPhone.getText().trim();
                String specialty = selectedToggleText(specialtyGroup);
                double salary = Double.parseDouble(tfSalary.getText().trim());

                if (name.isEmpty() || phone.isEmpty() || salary < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Name and Phone cannot be empty, and Salary must be >= 0.");
                    return;
                }

                String sql = "INSERT INTO trainers (trainer_id, name, phone, specialty, salary) VALUES (?, ?, ?, ?, ?)";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        pst.setString(2, name);
                        pst.setString(3, phone);
                        pst.setString(4, specialty);
                        pst.setDouble(5, salary);

                        int rows = pst.executeUpdate();
                        if (rows == 1) {
                            System.out.println("Trainer inserted: " + id);
                            loadTrainers();
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Trainer ID must be an integer and Salary must be a number.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnUpdate.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String name = tfName.getText().trim();
                String phone = tfPhone.getText().trim();
                String specialty = selectedToggleText(specialtyGroup);
                double salary = Double.parseDouble(tfSalary.getText().trim());

                if (name.isEmpty() || phone.isEmpty() || salary < 0) {
                    showAlert(Alert.AlertType.WARNING, "Validation Error",
                            "Name and Phone cannot be empty, and Salary must be >= 0.");
                    return;
                }

                String sql = "UPDATE trainers SET name = ?, phone = ?, specialty = ?, salary = ? WHERE trainer_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setString(1, name);
                        pst.setString(2, phone);
                        pst.setString(3, specialty);
                        pst.setDouble(4, salary);
                        pst.setInt(5, id);

                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Trainer updated: " + id);
                            loadTrainers();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No trainer found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Trainer ID must be an integer and Salary must be a number.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnDelete.setOnAction((ActionEvent event) -> {
            try {
                int id = Integer.parseInt(tfId.getText().trim());
                String sql = "DELETE FROM trainers WHERE trainer_id = ?";
                try (Connection conn = getConnectionOrAlert()) {
                    if (conn == null) {
                        return;
                    }
                    try (PreparedStatement pst = conn.prepareStatement(sql)) {
                        pst.setInt(1, id);
                        int rows = pst.executeUpdate();
                        if (rows > 0) {
                            System.out.println("Trainer deleted: " + id);
                            loadTrainers();
                            btnClear.fire();
                        } else {
                            showAlert(Alert.AlertType.INFORMATION, "Not Found", "No trainer found with ID " + id);
                        }
                    }
                }
            } catch (NumberFormatException ex) {
                showAlert(Alert.AlertType.ERROR, "Input Error", "Trainer ID must be an integer.");
            } catch (Exception ex) {
                System.out.println(ex.toString());
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        });

        btnBack.setOnAction((ActionEvent event) -> goToDashboard());

        return new Scene(root, 960, 560);
    }

    private void loadTrainers() {
        trainerList.clear();
        String sql = "SELECT trainer_id, name, phone, specialty, salary FROM trainers ORDER BY trainer_id";
        try (Connection conn = dbConn.DBConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql);
                 ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    trainerList.add(new Trainer(
                            res.getInt(1),
                            res.getString(2),
                            res.getString(3),
                            res.getString(4),
                            res.getDouble(5)
                    ));
                }
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
        }
    }

    // ==================== SCENE 6: SEARCH & FILTER MEMBERS ====================

    @SuppressWarnings("unchecked")
    private Scene createSearchScene() {
        Text txtTitle = sectionTitle("Search & Filter Members");
        Button btnBack = styledButton("Back to Dashboard", BTN_NEUTRAL);

        Label lblSearch = new Label("Search (Name or ID):");
        tfSearchQuery = new TextField();
        tfSearchQuery.setPromptText("Enter name or member ID...");
        tfSearchQuery.setPrefWidth(220);

        Label lblStatus = new Label("Status:");
        filterStatusGroup = new ToggleGroup();
        RadioButton rbAll = new RadioButton("All");
        rbAll.setToggleGroup(filterStatusGroup);
        rbAll.setSelected(true);
        RadioButton rbActive = new RadioButton("Active");
        rbActive.setToggleGroup(filterStatusGroup);
        RadioButton rbExpired = new RadioButton("Expired");
        rbExpired.setToggleGroup(filterStatusGroup);

        Button btnSearch = styledButton("Search", BTN_PRIMARY);
        Button btnReset = styledButton("Reset", BTN_NEUTRAL);

        HBox filterBar = new HBox(12, lblSearch, tfSearchQuery, lblStatus, rbAll, rbActive, rbExpired, btnSearch, btnReset);
        filterBar.setAlignment(Pos.CENTER_LEFT);
        filterBar.setStyle(CARD_STYLE);

        TableView<Member> tableView = new TableView<>();
        tableView.getColumns().addAll(
                col("ID", "memberId", 70),
                col("Name", "name", 180),
                col("Phone", "phone", 140),
                col("Gender", "gender", 90),
                col("Plan ID", "planId", 90),
                col("Trainer ID", "trainerId", 100),
                col("Status", "status", 110)
        );
        tableView.setItems(searchList);

        lblSearchCount = new Label("Results: 0");
        lblSearchCount.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        HBox headerRow = new HBox(20, txtTitle, btnBack);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        HBox footerRow = new HBox(lblSearchCount);
        footerRow.setAlignment(Pos.CENTER_LEFT);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle(BG_STYLE);
        root.setTop(new VBox(12, headerRow, filterBar));
        root.setCenter(tableView);
        BorderPane.setMargin(tableView, new Insets(15, 0, 15, 0));
        root.setBottom(footerRow);

        btnSearch.setOnAction((ActionEvent event) -> executeMemberSearch(true));
        tfSearchQuery.setOnAction((ActionEvent event) -> executeMemberSearch(true));
        rbAll.setOnAction((ActionEvent event) -> executeMemberSearch(true));
        rbActive.setOnAction((ActionEvent event) -> executeMemberSearch(true));
        rbExpired.setOnAction((ActionEvent event) -> executeMemberSearch(true));

        btnReset.setOnAction((ActionEvent event) -> {
            tfSearchQuery.clear();
            rbAll.setSelected(true);
            executeMemberSearch(true);
        });

        btnBack.setOnAction((ActionEvent event) -> goToDashboard());

        return new Scene(root, 960, 560);
    }

    private void executeMemberSearch(boolean showConnectionAlert) {
        searchList.clear();
        String keyword = tfSearchQuery.getText().trim().toLowerCase();
        String statusFilter = selectedToggleText(filterStatusGroup);

        StringBuilder sql = new StringBuilder(
                "SELECT member_id, name, phone, gender, plan_id, trainer_id, status FROM members WHERE 1=1");
        if (!keyword.isEmpty()) {
            sql.append(" AND (LOWER(name) LIKE ? OR TO_CHAR(member_id) = ?)");
        }
        if (!"All".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND status = ?");
        }
        sql.append(" ORDER BY member_id");

        try (Connection conn = showConnectionAlert ? getConnectionOrAlert() : dbConn.DBConnection()) {
            if (conn == null) {
                lblSearchCount.setText("Results: 0");
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(sql.toString())) {
                int paramIndex = 1;
                if (!keyword.isEmpty()) {
                    pst.setString(paramIndex++, "%" + keyword + "%");
                    pst.setString(paramIndex++, keyword);
                }
                if (!"All".equalsIgnoreCase(statusFilter)) {
                    pst.setString(paramIndex++, statusFilter);
                }
                try (ResultSet res = pst.executeQuery()) {
                    while (res.next()) {
                        searchList.add(new Member(
                                res.getInt(1),
                                res.getString(2),
                                res.getString(3),
                                res.getString(4),
                                res.getInt(5),
                                res.getInt(6),
                                res.getString(7)
                        ));
                    }
                }
            }
            lblSearchCount.setText("Results: " + searchList.size());
        } catch (Exception ex) {
            System.out.println(ex.toString());
            if (showConnectionAlert) {
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        }
    }

    // ==================== SCENE 7: REVENUE & SUMMARY REPORT ====================

    @SuppressWarnings("unchecked")
    private Scene createReportScene() {
        Text txtTitle = sectionTitle("Revenue & Summary Report (JOIN)");
        Button btnRefresh = styledButton("Refresh Report", BTN_PRIMARY);
        Button btnBack = styledButton("Back to Dashboard", BTN_NEUTRAL);
        HBox topRow = new HBox(15, txtTitle, btnRefresh, btnBack);
        topRow.setAlignment(Pos.CENTER_LEFT);

        TableView<MemberReport> tableView = new TableView<>();
        tableView.getColumns().addAll(
                col("ID", "memberId", 55),
                col("Member Name", "memberName", 145),
                col("Status", "status", 85),
                col("Plan", "planName", 110),
                col("Months", "durationMonths", 70),
                col("Price", "price", 95),
                col("Trainer", "trainerName", 145),
                col("Specialty", "specialty", 120)
        );
        tableView.setItems(reportList);

        lblMaxPrice = new Label("0.00 EGP");
        lblMinPrice = new Label("0.00 EGP");
        lblSumRevenue = new Label("0.00 EGP");

        VBox maxCard = statCard("Highest Plan Price (MAX)", lblMaxPrice, BTN_WARNING);
        VBox minCard = statCard("Lowest Plan Price (MIN)", lblMinPrice, BTN_PRIMARY);
        VBox sumCard = statCard("Total Revenue (SUM)", lblSumRevenue, BTN_SUCCESS);
        HBox summaryCards = new HBox(20, maxCard, minCard, sumCard);
        summaryCards.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle(BG_STYLE);
        root.setTop(topRow);
        root.setCenter(tableView);
        BorderPane.setMargin(tableView, new Insets(15, 0, 15, 0));
        root.setBottom(summaryCards);

        btnRefresh.setOnAction((ActionEvent event) -> loadReport(true));
        btnBack.setOnAction((ActionEvent event) -> goToDashboard());

        return new Scene(root, 960, 560);
    }

    private void loadReport(boolean showConnectionAlert) {
        reportList.clear();
        String joinSql = "SELECT m.member_id, m.name, m.status, p.plan_name, p.duration_months, "
                + "p.price, t.name, t.specialty "
                + "FROM members m "
                + "JOIN plans p ON m.plan_id = p.plan_id "
                + "JOIN trainers t ON m.trainer_id = t.trainer_id "
                + "ORDER BY m.member_id";
        String minMaxSql = "SELECT NVL(MAX(price), 0), NVL(MIN(price), 0) FROM plans";
        String sumSql = "SELECT NVL(SUM(p.price), 0) FROM members m JOIN plans p ON m.plan_id = p.plan_id";

        try (Connection conn = showConnectionAlert ? getConnectionOrAlert() : dbConn.DBConnection()) {
            if (conn == null) {
                return;
            }
            try (PreparedStatement pst = conn.prepareStatement(joinSql);
                 ResultSet res = pst.executeQuery()) {
                while (res.next()) {
                    reportList.add(new MemberReport(
                            res.getInt(1),
                            res.getString(2),
                            res.getString(3),
                            res.getString(4),
                            res.getInt(5),
                            res.getDouble(6),
                            res.getString(7),
                            res.getString(8)
                    ));
                }
            }
            try (PreparedStatement pstMinMax = conn.prepareStatement(minMaxSql);
                 ResultSet resMinMax = pstMinMax.executeQuery()) {
                if (resMinMax.next()) {
                    lblMaxPrice.setText(String.format(Locale.US, "%.2f EGP", resMinMax.getDouble(1)));
                    lblMinPrice.setText(String.format(Locale.US, "%.2f EGP", resMinMax.getDouble(2)));
                }
            }
            try (PreparedStatement pstSum = conn.prepareStatement(sumSql);
                 ResultSet resSum = pstSum.executeQuery()) {
                if (resSum.next()) {
                    lblSumRevenue.setText(String.format(Locale.US, "%.2f EGP", resSum.getDouble(1)));
                }
            }
        } catch (Exception ex) {
            System.out.println(ex.toString());
            if (showConnectionAlert) {
                showAlert(Alert.AlertType.ERROR, "Database Error", ex.getMessage());
            }
        }
    }

    // ==================== NAVIGATION & UI HELPERS ====================

    private void goToDashboard() {
        refreshDashboardStats(false);
        navigateTo(dashboardScene, "Gym Membership System - Dashboard");
    }

    private void goToMembers() {
        loadPlans();
        loadTrainers();
        loadMembers();
        navigateTo(membersScene, "Gym Membership System - Members Management");
    }

    private void goToPlans() {
        loadPlans();
        navigateTo(plansScene, "Gym Membership System - Membership Plans");
    }

    private void goToTrainers() {
        loadTrainers();
        navigateTo(trainersScene, "Gym Membership System - Trainers Management");
    }

    private void goToSearch() {
        tfSearchQuery.clear();
        for (Toggle toggle : filterStatusGroup.getToggles()) {
            RadioButton rb = (RadioButton) toggle;
            if ("All".equalsIgnoreCase(rb.getText())) {
                rb.setSelected(true);
                break;
            }
        }
        executeMemberSearch(false);
        navigateTo(searchScene, "Gym Membership System - Search & Filter");
    }

    private void goToReport() {
        loadReport(false);
        navigateTo(reportScene, "Gym Membership System - Revenue & Summary Report");
    }

    private void navigateTo(Scene scene, String title) {
        primaryStage.setScene(scene);
        primaryStage.setTitle(title);
        primaryStage.centerOnScreen();
    }

    private Connection getConnectionOrAlert() {
        Connection conn = dbConn.DBConnection();
        if (conn == null) {
            showAlert(Alert.AlertType.ERROR, "Connection Error",
                    "Could not connect to Oracle DB. Check Oracle XE service, credentials in dbConn.java, and ojdbc jar.");
        }
        return conn;
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private Text sectionTitle(String text) {
        Text title = new Text(text);
        title.setStyle(TITLE_STYLE);
        return title;
    }

    private Button styledButton(String text, String bgColor) {
        Button btn = new Button(text);
        btn.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: white; "
                + "-fx-font-weight: bold; -fx-padding: 7 14; -fx-background-radius: 5;");
        return btn;
    }

    private Button navButton(String text, String bgColor) {
        Button btn = styledButton(text, bgColor);
        btn.setPrefWidth(220);
        btn.setPrefHeight(50);
        return btn;
    }

    private VBox statCard(String title, Label valueLabel, String accentColor) {
        Label lblTitle = new Label(title);
        lblTitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569; -fx-font-weight: bold;");
        valueLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: " + accentColor + ";");
        VBox card = new VBox(8, lblTitle, valueLabel);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(230);
        card.setStyle(CARD_STYLE);
        return card;
    }

    private <S, T> TableColumn<S, T> col(String title, String property, double width) {
        TableColumn<S, T> column = new TableColumn<>(title);
        column.setCellValueFactory(new PropertyValueFactory<>(property));
        column.setPrefWidth(width);
        return column;
    }

    private String selectedToggleText(ToggleGroup group) {
        RadioButton selected = (RadioButton) group.getSelectedToggle();
        return selected != null ? selected.getText() : "";
    }

    private void selectToggleByText(ToggleGroup group, String value) {
        if (value == null) {
            return;
        }
        for (Toggle toggle : group.getToggles()) {
            RadioButton rb = (RadioButton) toggle;
            if (rb.getText().equalsIgnoreCase(value)) {
                rb.setSelected(true);
                return;
            }
        }
    }

    private void selectPlanById(ComboBox<Plan> comboBox, int planId) {
        for (Plan p : comboBox.getItems()) {
            if (p.getPlanId() == planId) {
                comboBox.setValue(p);
                return;
            }
        }
        comboBox.setValue(null);
    }

    private void selectTrainerById(ComboBox<Trainer> comboBox, int trainerId) {
        for (Trainer t : comboBox.getItems()) {
            if (t.getTrainerId() == trainerId) {
                comboBox.setValue(t);
                return;
            }
        }
        comboBox.setValue(null);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
