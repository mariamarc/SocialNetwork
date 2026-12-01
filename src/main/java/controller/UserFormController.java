package controller;

import domain.User;
import exception.ValidationException;
import javafx.fxml.FXML;

import javafx.scene.control.TextField;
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
        User result;

        try{
            result = user;
            if(result == null){
                service.addUser(firstName, lastName);
            }
            else{
                service.updateUser(result.getId(), firstName, lastName);
            }
        }
        catch(ValidationException e){

            return;
        }
        catch(RuntimeException e){
            return;
        }
    }
}
