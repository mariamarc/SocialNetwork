package controller;

import domain.User;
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
    private static final int PAGE_SIZE = 3;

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
    private Pageable pageable = new Pageable(1, PAGE_SIZE);
    private Page<User> page = new Page<>(List.of(), 1);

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
        loadPage();
    }

    private void loadPage() {
        try{
            int pageNr = pageable.getPageNumber();
            page = fetchPage();

            usersTable.setItems(FXCollections.observableArrayList(page.getElementsOnPage()));
        }
        catch(ServiceException e){
            Alerts.error(usersTable, "Database error", e.getMessage());
        }

        int totalNrOfPages = (page.getTotalNumberOfElements() + pageSize - 1) / pageSize;
        pageLabel.setText("Page " + pageable.getPageNumber() + " of " + totalNrOfPages);
    }

    private Page<User> fetchPage() {
        return userService.findUsersOnPage(0, pageSize);
    }

    @FXML
    private void onPrevious(ActionEvent actionEvent) {
        loadPage();
    }

    @FXML
    private void onNext(ActionEvent actionEvent) {
        loadPage();
    }

    @FXML
    private void onAdd(ActionEvent actionEvent) {
        openForm(null, "Add movie");
    }

    @FXML
    private void onUpdate(ActionEvent actionEvent) {
    }

    @FXML
    private void onDelete(ActionEvent actionEvent) {
    }

    private void openForm(User user, String title){
        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/resources/views/main-view.fxml"));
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
