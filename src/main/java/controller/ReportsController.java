package controller;

import domain.User;
import domain.report.FriendSuggestion;
import domain.report.HistoryEntry;
import domain.report.MonthCount;
import domain.report.StatusCount;
import domain.report.UserStat;
import exception.RepoException;
import exception.ServiceException;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import service.ReportService;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controller of the Reports window. Every tab shows one report for the current user,
 * computed when its button is pressed.
 */
public class ReportsController {

    @FXML private Label userLabel;

    // R1. History
    @FXML private DatePicker fromDatePicker;
    @FXML private DatePicker toDatePicker;
    @FXML private TableView<HistoryEntry> historyTable;
    @FXML private TableColumn<HistoryEntry, LocalDateTime> historyDateColumn;
    @FXML private TableColumn<HistoryEntry, String> historyTypeColumn;
    @FXML private TableColumn<HistoryEntry, String> historyDescriptionColumn;

    // R2. Top N users
    @FXML private Spinner<Integer> topNSpinner;
    @FXML private TableView<UserStat> topTable;
    @FXML private TableColumn<UserStat, Long> topIdColumn;
    @FXML private TableColumn<UserStat, String> topFirstNameColumn;
    @FXML private TableColumn<UserStat, String> topLastNameColumn;
    @FXML private TableColumn<UserStat, Long> topFriendsColumn;

    // R3. Friend suggestions
    @FXML private TableView<FriendSuggestion> suggestionsTable;
    @FXML private TableColumn<FriendSuggestion, Long> suggestionIdColumn;
    @FXML private TableColumn<FriendSuggestion, String> suggestionFirstNameColumn;
    @FXML private TableColumn<FriendSuggestion, String> suggestionLastNameColumn;
    @FXML private TableColumn<FriendSuggestion, Long> suggestionMutualColumn;

    // R4. Statistics
    @FXML private PieChart statusChart;
    @FXML private BarChart<String, Number> monthsChart;

    private ReportService reportService;
    private User user;

    private final ObservableList<HistoryEntry> historyObservableList = FXCollections.observableArrayList();
    private final ObservableList<UserStat> topObservableList = FXCollections.observableArrayList();
    private final ObservableList<FriendSuggestion> suggestionsObservableList = FXCollections.observableArrayList();

    @FXML
    private void initialize(){
        // each column reads its value from the record directly
        historyDateColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().date()));
        historyTypeColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().type()));
        historyDescriptionColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().description()));
        historyTable.setItems(historyObservableList);

        topIdColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().user().getId()));
        topFirstNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getFirstName()));
        topLastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getLastName()));
        topFriendsColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().nrFriends()));
        topTable.setItems(topObservableList);

        suggestionIdColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().user().getId()));
        suggestionFirstNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getFirstName()));
        suggestionLastNameColumn.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().user().getLastName()));
        suggestionMutualColumn.setCellValueFactory(cell -> new SimpleObjectProperty<>(cell.getValue().mutualFriends()));
        suggestionsTable.setItems(suggestionsObservableList);

        topNSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 5));
    }

    /**
     * Gives the controller the service it needs and the user whose reports are shown.
     * @param reportService the service that computes the reports
     * @param user          the current user
     */
    public void setService(ReportService reportService, User user){
        this.reportService = reportService;
        this.user = user;
        userLabel.setText("Reports for " + user.getFirstName() + " " + user.getLastName());
    }

    /**
     * R1. Shows the history of the user in the chosen period.
     */
    @FXML
    private void onShowHistory(){
        LocalDate from = fromDatePicker.getValue();
        LocalDate to = toDatePicker.getValue();

        if(from == null || to == null){
            Alerts.error(historyTable, "Invalid period", "Select both dates!");
            return;
        }
        if(from.isAfter(to)){
            Alerts.error(historyTable, "Invalid period", "The start date must be before the end date!");
            return;
        }

        try{
            List<HistoryEntry> history = reportService.getHistory(user.getId(), from, to);
            historyObservableList.setAll(history);
            if(history.isEmpty()){
                Alerts.info(historyTable, "Empty report", "There is no activity in this period.");
            }
        }
        catch(ServiceException | RepoException e){
            Alerts.error(historyTable, "Error", e.getMessage());
        }
    }

    /**
     * R2. Shows the top N users by number of friends.
     */
    @FXML
    private void onShowTop(){
        try{
            List<UserStat> top = reportService.getTopUsers(topNSpinner.getValue());
            topObservableList.setAll(top);
            if(top.isEmpty()){
                Alerts.info(topTable, "Empty report", "There are no users.");
            }
        }
        catch(ServiceException | RepoException e){
            Alerts.error(topTable, "Error", e.getMessage());
        }
    }

    /**
     * R3. Shows the friend suggestions for the user.
     */
    @FXML
    private void onShowSuggestions(){
        try{
            List<FriendSuggestion> suggestions = reportService.getFriendSuggestions(user.getId());
            suggestionsObservableList.setAll(suggestions);
            if(suggestions.isEmpty()){
                Alerts.info(suggestionsTable, "Empty report", "There are no friend suggestions for this user.");
            }
        }
        catch(ServiceException | RepoException e){
            Alerts.error(suggestionsTable, "Error", e.getMessage());
        }
    }

    /**
     * R4. Shows the number of requests per status (PieChart) and the new friendships per month (BarChart).
     */
    @FXML
    private void onShowStatistics(){
        try{
            List<StatusCount> statuses = reportService.getRequestsPerStatus(user.getId());
            List<MonthCount> months = reportService.getNewFriendshipsPerMonth(user.getId());

            List<PieChart.Data> slices = statuses.stream()
                    .filter(s -> s.count() > 0)
                    .map(s -> new PieChart.Data(s.status() + " (" + s.count() + ")", s.count()))
                    .collect(Collectors.toList());
            statusChart.getData().setAll(slices);

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.getData().setAll(months.stream()
                    .map(m -> new XYChart.Data<String, Number>(m.month().toString(), m.count()))
                    .collect(Collectors.toList()));
            monthsChart.getData().setAll(List.of(series));

            if(slices.isEmpty() && months.isEmpty()){
                Alerts.info(statusChart, "Empty report", "This user has no requests and no friendships.");
            }
        }
        catch(ServiceException | RepoException e){
            Alerts.error(statusChart, "Error", e.getMessage());
        }
    }
}
