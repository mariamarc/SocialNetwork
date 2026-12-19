package controller;

import domain.FriendRequest;
import domain.FriendRequestStatus;
import domain.User;
import exception.RepoException;
import exception.ServiceException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.fxml.FXMLLoader;
import javafx.scene.input.KeyCode;
import javafx.stage.Modality;
import javafx.stage.Stage;

import service.FriendRequestService;
import service.FriendshipService;
import service.ReportService;
import service.UserService;
import util.observer.ChangeEvent;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;


public class MainController implements Observer<ChangeEvent> {

    // Elementes for USER info

    // user table
    @FXML private TableView<User> usersTable;
    // user columns
    @FXML private TableColumn<User, Long> idColumn;
    @FXML private TableColumn<User, String> firstNameColumn;
    @FXML private TableColumn<User, String> lastNameColumn;
    // buttons for previous and next + label for page
    @FXML private Button previousButton;
    @FXML private Button nextButton;
    @FXML private Label pageLabel;
    // CRUD buttons + send request button
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private Button sendRequestButton;
    @FXML private Button reportsButton;

    // Elements for FRIENDS info for a SELECTED User

    // labels for current user and page nr of friends
    @FXML private Label currentUserLabel;
    @FXML private Label friendsPageLabel;

    // table for friends table
    @FXML private TableView<User> friendsTable;
    // columns for friends table
    @FXML private TableColumn<User, Long> friendIdColumn;
    @FXML private TableColumn<User, String> friendFirstNameColumn;
    @FXML private TableColumn<User, String> friendLastNameColumn;
    // buttons for previous and next friends
    @FXML private Button friendsPreviousButton;
    @FXML private Button friendsNextButton;

    // the current user (selected)
    private User selectedUser;
    // info for paging in friends table (page nr + total nr of pages)
    private int friendsPageNr = 0;
    private int totalNrOfFriendsPages;

    // Elements for the FRIENDS REQUESTS for a SELECTED User

    // table for requests
    @FXML private TableView<FriendRequest> requestsTable;
    // columns for the requests table
    @FXML private TableColumn<FriendRequest, Long> fromColumn;
    @FXML private TableColumn<FriendRequest, FriendRequestStatus> statusColumn;
    @FXML private TableColumn<FriendRequest, LocalDateTime> dateColumn;
    // buttons for accept and reject requests
    @FXML private Button acceptButton;
    @FXML private Button rejectButton;

    // Services
    private UserService userService;
    private FriendshipService friendshipService;
    private FriendRequestService friendRequestService;
    private ReportService reportService;

    private int pageSize;
    private Pageable pageable;
    private Page<User> page = new Page<>(List.of(), 1);
    private int pageNr; // for user table
    private int totalNrOfPages; // for user table


    // observers
    private final ObservableList<User> userObservableList = FXCollections.observableArrayList();
    private final ObservableList<User> friendshipObservableList = FXCollections.observableArrayList();
    private final ObservableList<FriendRequest> requestObservableList = FXCollections.observableArrayList();

    @FXML
    private void initialize(){

        // initialize the users table
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        usersTable.setItems(userObservableList);

        var noUserSelection = usersTable.getSelectionModel().selectedItemProperty().isNull();
        deleteButton.disableProperty().bind(noUserSelection);
        updateButton.disableProperty().bind(noUserSelection);
        if (sendRequestButton != null) {
            sendRequestButton.disableProperty().bind(noUserSelection);
        }
        reportsButton.disableProperty().bind(noUserSelection);

        usersTable.setOnKeyPressed(x -> {
            if(x.getCode() == KeyCode.ESCAPE){
                usersTable.getSelectionModel().clearSelection();
            }
        });

        usersTable.getSelectionModel().selectedItemProperty().addListener((obs, oldUser, newUser) -> {
            if(newUser != null){
                selectedUser = newUser;
                friendsPageNr = 1;
                refreshCurrentUser();
            }
        });


        // initialize the friends table
        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("firstName"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("lastName"));
        friendsTable.setItems(friendshipObservableList);


        // initialize the friend request table
        fromColumn.setCellValueFactory(new PropertyValueFactory<>("fromId"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("requestedDate"));
        requestsTable.setItems(requestObservableList);

        var noRequestSelection = requestsTable.getSelectionModel().selectedItemProperty().isNull();
        acceptButton.disableProperty().bind(noRequestSelection);
        rejectButton.disableProperty().bind(noRequestSelection);


    }

    public void setServices(UserService userService, FriendshipService friendshipService, FriendRequestService friendRequestService,
                            ReportService reportService, int pageSize){
        this.userService = userService;
        this.userService.addObserver(this);

        this.friendshipService = friendshipService;
        this.friendshipService.addObserver(this);

        this.friendRequestService = friendRequestService;
        this.friendRequestService.addObserver(this);

        this.reportService = reportService;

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
                userObservableList.clear();

            } else {
                if (pageNr > totalNrOfPages) {
                    pageNr = totalNrOfPages;
                    pageable = new Pageable(pageNr, pageSize);
                    page = fetchPage();
                }
                userObservableList.setAll(page.getElementsOnPage());
            }

            previousButton.setDisable(pageNr <= 1);
            nextButton.setDisable(totalNrOfPages == 0 || pageNr >= totalNrOfPages);
            pageLabel.setText("Page " + pageNr + " of " + totalNrOfPages);

        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(usersTable, "Database error", e.getMessage());
        }
    }

    private Page<User> fetchPage() {
        return userService.findUsersOnPage(pageable.getPageNumber() - 1, pageSize);
    }

    @Override
    public void update(ChangeEvent event){
        loadPage();
        refreshCurrentUser();
    }

    private void refreshCurrentUser() {
        if (selectedUser == null) {
            currentUserLabel.setText("Select a user");
            return;
        }
        try {
            selectedUser = userService.getUser(selectedUser.getId());
            currentUserLabel.setText("Friends and requests of " + selectedUser.getFirstName() + " "
                    + selectedUser.getLastName() + " (id " + selectedUser.getId() + ")");
            loadFriendsPage();
            loadRequestsPage();

        } catch (ServiceException e) {
            selectedUser = null;
            friendsPageNr = 0;
            currentUserLabel.setText("Select a user");
            friendshipObservableList.clear();
            requestObservableList.clear();
        }
    }

    private void loadFriendsPage() {
        try{
            Page<User> friendsPage = friendshipService.findFriendsOnPage(this.selectedUser.getId(), friendsPageNr - 1, pageSize);
            totalNrOfFriendsPages = (friendsPage.getTotalNumberOfElements() + pageSize - 1) / pageSize;

            if (totalNrOfFriendsPages == 0) {
                friendsPageNr = 1;

                //friendsTable.setItems(FXCollections.observableArrayList());
                friendshipObservableList.clear();
            } else {
                if (friendsPageNr > totalNrOfFriendsPages) {
                    friendsPageNr = totalNrOfFriendsPages;
                    friendsPage = friendshipService.findFriendsOnPage(this.selectedUser.getId(), friendsPageNr - 1, pageSize);
                }
                friendshipObservableList.setAll(friendsPage.getElementsOnPage());
            }

            friendsPreviousButton.setDisable(friendsPageNr <= 1);
            friendsNextButton.setDisable(totalNrOfFriendsPages == 0 || friendsPageNr >= totalNrOfFriendsPages);
            friendsPageLabel.setText("Page " + friendsPageNr + " of " + totalNrOfFriendsPages);

        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(friendsTable, "Database error", e.getMessage());
        }
    }

    private void loadRequestsPage() {
        try{
            List<FriendRequest> friendRequests = friendRequestService.getReceivedRequests(this.selectedUser.getId());
            requestObservableList.setAll(friendRequests);

        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(requestsTable, "Database error", e.getMessage());
        }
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
            return;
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


    /**
     * Opens the Reports window for the selected user.
     * @param actionEvent the click on the Reports button
     */
    @FXML
    private void onReports(ActionEvent actionEvent) {
        if(selectedUser == null){
            Alerts.error(usersTable, "Reports", "Select a user first!");
            return;
        }

        try{
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/reports-view.fxml"));
            Stage dialog = new Stage();
            dialog.setScene(new Scene(loader.load()));
            ReportsController controller = loader.getController();
            controller.setService(reportService, selectedUser);
            Stage owner = (Stage) usersTable.getScene().getWindow();
            dialog.initOwner(owner);
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.getIcons().setAll(owner.getIcons());
            dialog.setTitle("Reports");
            dialog.showAndWait();
        } catch(IOException e){
            Alerts.error(usersTable, "Error", "Can't open the reports: " + e.getMessage());
        }
    }

    @FXML private void onFriendsPrevious() {
        if (friendsPageNr > 1) {
            friendsPageNr--;
            loadFriendsPage();
        }
    }

    @FXML private void onFriendsNext() {
        if (friendsPageNr < totalNrOfFriendsPages) {
            friendsPageNr++;
            loadFriendsPage();
        }
    }

    @FXML private void onSendRequest() {
        if(selectedUser == null){
            Alerts.error(usersTable, "Send reuqest", "Select a user first!");
            return;
        }

        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Send friend request");
        dialog.setHeaderText("From " + selectedUser.getFirstName() + " " + selectedUser.getLastName());
        dialog.setContentText("Id of the user: ");

        Optional<String> result = dialog.showAndWait();
        if(result.isEmpty()){
            return;
        }

        try{
            Long toId = Long.parseLong(result.get().trim());
            friendRequestService.sendRequest(selectedUser.getId(), toId);
            Alerts.info(usersTable, "Request sent", "The friend request was sent");
        }
        catch(NumberFormatException e){
            Alerts.error(usersTable, "Send failed", "The id must be an integer");
        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(usersTable, "Send failed", e.getMessage());
        }
    }

    @FXML private void onAccept() {
        FriendRequest currentRequest = requestsTable.getSelectionModel().getSelectedItem();
        try{
            friendRequestService.respond(currentRequest.getId(), selectedUser.getId(), FriendRequestStatus.APPROVED);
        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(requestsTable, "Error", "Could not accept request: " + e.getMessage());
        }
    }

    @FXML private void onReject() {
        FriendRequest currentRequest = requestsTable.getSelectionModel().getSelectedItem();
        try{
            friendRequestService.respond(currentRequest.getId(), selectedUser.getId(), FriendRequestStatus.REJECTED);
        }
        catch(ServiceException | RepoException | IllegalArgumentException e){
            Alerts.error(requestsTable, "Error", "Could not accept request: " + e.getMessage());
        }
    }
}
