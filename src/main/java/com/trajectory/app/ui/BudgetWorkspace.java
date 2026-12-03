package com.trajectory.app.ui;

import com.trajectory.app.data.BudgetRepository;
import com.trajectory.app.data.SchemaInitializer;
import com.trajectory.app.data.UserRepository;
import com.trajectory.app.model.User;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

// Opens Budget and shows the selected profile's saved entries from a previous session
public class BudgetWorkspace {

    private final UserRepository users = new UserRepository();
    private final BudgetRepository budgets = new BudgetRepository();
    private User activeUser;

    /**
     * Opens Budget using the profile selected for this session
     *
     * @return the page, or null if the user cancels or the database cannot be opened
     */
    public BudgetPage open() {

        try {
            User user = getOrChooseProfile();
            if (user == null) {
                return null;
            }

            BudgetPage page = new BudgetPage(user.getDatabaseID());
            page.setBudgets(budgets.findByUserID(user.getDatabaseID()));
            return page;
        } catch (RuntimeException exception) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setHeaderText("Could not open Budget");
            alert.setContentText("Check that Trajectory can access its local database and try again.");
            alert.showAndWait();
            return null;
        }
    }

    /**
     * Returns the active profile or asks the user to choose one
     *
     * @return the selected profile, or null if the user cancels
     */
    public User getOrChooseProfile() {

        if (activeUser == null) {
            SchemaInitializer.initialize();
            activeUser = chooseProfile();
        }
        return activeUser;
    }

    // Lets the user explicitly choose a saved profile or have option to create a new one
    private User chooseProfile() {

        List<User> savedUsers = users.findAll();
        List<String> choices = new ArrayList<>();
        for (User user : savedUsers) {
            choices.add(user.getName() + " (ID " + user.getDatabaseID() + ")");
        }
        String createOption = "Create a new profile";
        choices.add(createOption);

        ChoiceDialog<String> dialog = new ChoiceDialog<>(choices.getFirst(), choices);
        dialog.setTitle("Trajectory Profiles");
        dialog.setHeaderText("Choose a profile for Trajectory");
        dialog.setContentText("Profile");
        String choice = dialog.showAndWait().orElse(null);
        if (choice == null) {
            return null;
        }
        if (choice.equals(createOption)) {
            return createProfile();
        }
        return savedUsers.get(choices.indexOf(choice));
    }

    // Saves a profile when the user confirms the dialog
    private User createProfile() {

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("New Profile");
        dialog.setHeaderText("Enter a name for the profile");
        dialog.getDialogPane().lookupButton(ButtonType.OK).disableProperty()
                .bind(dialog.getEditor().textProperty().map(String::isBlank));

        String name = dialog.showAndWait().orElse(null);
        if (name == null || name.isBlank()) {
            return null;
        }

        User user = new User(name.strip());
        users.save(user);
        return user;
    }
}
