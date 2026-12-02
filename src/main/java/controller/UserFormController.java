package controller;

import domain.User;
import exception.RepoException;
import exception.ServiceException;
import exception.ValidationException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.TextField;
import javafx.stage.Stage;
import service.UserService;

public class UserFormController {
    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;

    private UserService service;
    private User user;
    private boolean saved = false;

    public void setService(UserService userService, User user) {
        this.service = userService;
        this.user = user;
        if(user != null){
            firstNameField.setText(user.getFirstName());
            lastNameField.setText(user.getLastName());
        }
    }

    public boolean isSaved(){
        return saved;
    }

    @FXML
    private void onSave(){
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        try{
            if(user == null){
                long id = service.addUser(firstName, lastName);
                Alerts.info(firstNameField, "User added", "The new user has id " + id);
            }
            else{
                service.updateUser(user.getId(), firstName, lastName);
            }
            saved = true;
        }
        catch(ValidationException e){
            Alerts.error(firstNameField, "Invalid user", e.getMessage());
            return;
        }
        catch (ServiceException | RepoException | IllegalArgumentException e) {
            Alerts.error(firstNameField, "Save failed", e.getMessage());
        }

        close();
    }

    @FXML
    public void onCancel() {
        close();
    }

    private void close(){
        ((Stage) firstNameField.getScene().getWindow()).close();
    }
}
