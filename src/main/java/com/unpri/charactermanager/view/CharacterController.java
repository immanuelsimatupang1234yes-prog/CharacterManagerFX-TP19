package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.VBox;

public class CharacterController {

    private static final String ALL_ROLES = "SEMUA";

    @FXML private Label countLabel;
    @FXML private ComboBox<String> filterCombo;
    @FXML private TextField nameField;
    @FXML private Label nameCounter;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Label messageLabel;
    @FXML private Button saveButton;
    @FXML private Button deleteButton;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;
    @FXML private Label avgLevelLabel;

    private CharacterManager manager;

    @FXML
    private void initialize() {
        typeCombo.getItems().setAll(CharacterType.values());
        typeCombo.getSelectionModel().selectFirst();
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1));

        filterCombo.getItems().add(ALL_ROLES);
        for (CharacterType type : CharacterType.values()) {
            filterCombo.getItems().add(type.name());
        }
        filterCombo.getSelectionModel().selectFirst();

        saveButton.setDisable(true);
        deleteButton.setDisable(true);

        nameField.textProperty().addListener(
                (observable, oldText, newText) -> onNameChanged(newText));

        clearMessage();
    }

    private void onNameChanged(String newText) {
        String text = newText == null ? "" : newText;
        nameCounter.setText(text.length() + "/20");
        saveButton.setDisable(text.trim().isEmpty());
        clearMessage();
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    @FXML
    private void handleSave() {
        clearMessage();

        String name = nameField.getText().trim();
        String problem = validateName(name);
        if (problem != null) {
            showError(problem, nameField);
            nameField.requestFocus();
            return;
        }

        int level;
        try {
            level = Integer.parseInt(levelSpinner.getEditor().getText().trim());
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka", levelSpinner);
            return;
        }

        CharacterType role = typeCombo.getValue();

        try {
            manager.addCharacter(new Character(name, role, level));
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage(), levelSpinner);
            return;
        }

        resetForm();
        showSuccess("Tersimpan: " + name);
        nameField.requestFocus();
        refreshList();
    }

    @FXML
    private void handleReset() {
        resetForm();
        nameField.requestFocus();
    }

    @FXML
    private void handleNameKey(KeyEvent event) {
        if (event.getCode() == KeyCode.ESCAPE) {
            resetForm();
            event.consume();
        }
    }

    @FXML
    private void handleFilter() {
        if (manager == null) {
            return;
        }
        refreshList();
    }

    @FXML
    private void handleDelete() {
        // Akan dilengkapi pada Commit #6 (Mini-Challenge)
    }

    private void resetForm() {
        nameField.clear();
        typeCombo.getSelectionModel().selectFirst();
        levelSpinner.getValueFactory().setValue(1);
        clearMessage();
    }

    private String validateName(String name) {
        if (name.isEmpty())                 return "Nama wajib diisi";
        if (name.length() < 3 || name.length() > 20)
                                            return "Nama harus 3-20 karakter";
        if (!name.matches("[A-Za-z ]+"))    return "Nama hanya huruf dan spasi";
        if (manager.isNameTaken(name))      return "Nama sudah dipakai";
        return null;
    }

    private void refreshList() {
        if (manager == null) return;

        cardsBox.getChildren().clear();
        for (Character c : manager.getAllCharacters()) {
            cardsBox.getChildren().add(createCard(c));
        }

        int total = manager.getTotalCharacters();
        double avgLevel = manager.getAverageLevel();

        countLabel.setText(total + " karakter");
        statusLabel.setText("Total: " + total + " karakter  |  Siap");
        if (avgLevelLabel != null) {
            avgLevelLabel.setText(String.format("Rata-rata Level: %.1f", avgLevel));
        }
    }

    private Label createCard(Character c) {
        String info = c.getName() + " | " + c.getType()
                    + " | Lv." + c.getLevel()
                    + " | HP:" + c.getHitPoints()
                    + " | ATK:" + c.getAttackPower();
        Label card = new Label(info);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: #dfe6e9; -fx-background-radius: 6; -fx-padding: 8 12;");
        return card;
    }

    private void showError(String text, Control source) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #d63031;");
        source.setStyle("-fx-border-color: #d63031; -fx-border-width: 2;");
    }

    private void showSuccess(String text) {
        messageLabel.setText(text);
        messageLabel.setStyle("-fx-text-fill: #0a8f6a;");
    }

    private void clearMessage() {
        messageLabel.setText(" ");
        messageLabel.setStyle("");
        nameField.setStyle("");
        levelSpinner.setStyle("");
    }
}