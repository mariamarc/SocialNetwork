package controller;

import domain.User;
import exception.RepoException;
import exception.ServiceException;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

import service.FriendshipService;
import service.UserService;
import util.paging.Page;
import util.paging.Pageable;

import java.io.IOException;
import java.util.List;


public class MainController {

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, Long> lastNameColumn;
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;

    private UserService userService;
    private FriendshipService friendshipService;
    private int pageSize;
    private Pageable pageable;
    private Page<User> page = new Page<>(List.of(), 1);
    private int pageNr;
    private int totalNrOfPages;

    @FXML
    private void initialize(){
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        var noSelection = usersTable.getSelectionModel().selectedItemProperty().isNull();
        deleteButton.disableProperty().bind(noSelection);
        updateButton.disableProperty().bind(noSelection);

        usersTable.setOnKeyPressed(x -> {
            if(x.getCode() == KeyCode.ESCAPE){
                usersTable.getSelectionModel().clearSelection();
            }
        });

    }

    public void setServices(UserService userService, FriendshipService friendshipService, int pageSize){
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.pageSize = pageSize;

        pageable = new Pageable(1, pageSize);
        loadPage();
    }

    private void loadPage() {
        try{
            pageNr = pageable.getPageNumber();
            page = fetchPage();
            totalNrOfPages = (page.getTotalNumberOfElements() + pageSize - 1) / pageSize;

            if (totalNrOfPages == 0) {
                pageNr = 1;
                pageable = new Pageable(1, pageSize);
                usersTable.setItems(FXCollections.observableArrayList());
            } else {
                if (pageNr > totalNrOfPages) {
                    pageNr = totalNrOfPages;
                    pageable = new Pageable(pageNr, pageSize);
                    page = fetchPage();
                }
                usersTable.setItems(FXCollections.observableArrayList(page.getElementsOnPage()));
            }

            previousButton.setDisable(pageNr <= 1);
            nextButton.setDisable(totalNrOfPages == 0 || pageNr >= totalNrOfPages);
            pageLabel.setText("Page " + pageNr + " of " + totalNrOfPages);

        }
        catch(ServiceException e){
            Alerts.error(usersTable, "Database error", e.getMessage());
        }
    }

    private Page<User> fetchPage() {
        return userService.findUsersOnPage(pageable.getPageNumber() - 1, pageSize);
    }

    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        pageable = new Pageable(pageNr - 1, pageSize);
        loadPage();
    }

    @FXML
    private void onNext(ActionEvent actionEvent) {
        pageable = new Pageable(pageNr + 1, pageSize);
        loadPage();
    }

    @FXML
    private void onAdd(ActionEvent actionEvent) {
        openForm(null, "Add user");
    }

    @FXML
    private void onUpdate(ActionEvent actionEvent) {
        User user = usersTable.getSelectionModel().getSelectedItem();
        openForm(user, "Update user");
    }

    @FXML
    private void onDelete(ActionEvent actionEvent) {
        User toDelete = usersTable.getSelectionModel().getSelectedItem();
        if(toDelete == null){
            return;
        }
        if(!Alerts.confirm(usersTable, "Delete user", "Delete user " + toDelete.getFirstName() + " " + toDelete.getLastName() + " with id " + toDelete.getId() + " ?")){
            return;
        }

        try{
            userService.removeUser(toDelete.getId());
        }
        catch(RepoException | ServiceException e){
            Alerts.error(usersTable, "Delete failed", "Error while deleting: " + e.getMessage());
        }

        Alerts.info(usersTable, "User deleted", toDelete.getFirstName() + " " + toDelete.getLastName() + " wad deleted.");
        loadPage();
    }

    private void openForm(User user, String title){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/add-edit-user-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            UserFormController controller = loader.getController();
            controller.setService(userService, user);
            Stage owner = (Stage) usersTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle(title);
            dialog.setResizable(false);
            dialog.showAndWait();
            if(controller.isSaved()){
                loadPage();
                usersTable.refresh();
            }
        } catch(IOException e){
            Alerts.error(usersTable, "Error", "Can't open the form: " + e.getMessage());
        }
    }


}
