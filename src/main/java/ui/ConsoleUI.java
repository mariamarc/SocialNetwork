package ui;

import domain.Friendship;
import domain.User;
import domain.criteria.UserCriteria;
import exception.ServiceException;
import exception.ValidationException;
import service.FriendshipService;
import service.UserService;
import util.paging.Page;

import java.util.List;
import java.util.Scanner;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

/**
 * Console UI interface for the social network.
 */
public class ConsoleUI {

    private final UserService userService;
    private final FriendshipService friendshipService;
    private final Scanner scanner;
    private final int pageSize;

    public ConsoleUI(UserService userService, FriendshipService friendshipService, int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.scanner = new Scanner(System.in);
        this.pageSize = pageSize;
    }

    public void run() {
        printMenu();
        System.out.print(">>> ");
        String command = scanner.nextLine().trim();

        switch (command) {
            // Users
            case "1":
                try {
                    uiAddUser();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "2":
                try {
                    uiUpdateUser();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "3":
                try {
                    uiRemoveUser();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "4":
                try {
                    uiShowAllUsers();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "4.1":
                try {
                    uiShowAllUsersWithGivenName();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "B1": // browse users
                try {
                    uiBrowseUsers();
                    break;
                } catch(ServiceException e){
                    System.out.println("Operation stopped: " + e.getMessage());
                    break;
                }
                // Friendships
            case "5":
                try {
                    uiAddFriendship();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "6":
                try {
                    uiRemoveFriendshipById();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                    break;
                }
            case "7":
                try {
                    uiShowAllFriendships();
                    break;
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                }
                break;
            case "B2":
                // browse friendships
                try{
                    uiBrowseFriends();
                    break;
                } catch(ServiceException e){
                    System.out.println("Operation stopped: " + e.getMessage());
                    break;
                }
            // Communities / Graph
            case "8":
                try {
                    uiShowNumberOfCommunities();
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                }
                break;
            case "9":
                try {
                    uiShowMostSociableCommunity();
                } catch (UnsupportedOperationException e) {
                    System.out.println("Application stopped: " + e.getMessage());
                }
                break;
            case "0":
                System.out.println("Bye bye <3\n");
                return; // This exits the recursion and stops the program
            default:
                System.out.println("Invalid option! Try again.\n");
        }
        System.out.println();

        // Recursion replaces the while(true) loop
        run();
    }

    private void printMenu() {
        System.out.println("============== SOCIAL NETWORK MENU ==============");
        System.out.println("--- Users :D ---");
        System.out.println(" 1. Add User");
        System.out.println(" 2. Update User");
        System.out.println(" 3. Remove User");
        System.out.println(" 4. Display All Users");
        System.out.println(" 4.1. Display All Users Having a Given Name");
        System.out.println(" B1. Browse users");
        System.out.println("--- Friendships <3 ---");
        System.out.println(" 5. Add Friendship");
        System.out.println(" 6. Remove Friendship");
        System.out.println(" 7. Display All Friendships");
        System.out.println(" B2. Browse friends of a given user");
        System.out.println("--- Community Statistics *-* ---");
        System.out.println(" 8. Number of communities (connected components)");
        System.out.println(" 9. Most sociable community (longest path)");
        System.out.println(" 0. Exit");
        System.out.println("==========================================================");
    }

    private void browse(Function<Integer, Page<User> > fetchPage){
        int pageNr = 0;
        while(true){
            Page<User> page = fetchPage.apply(pageNr);
            List<User> usersOnPage = page.getElementsOnPage();
            int totalUsers = page.getTotalNumberOfElements();

            if(usersOnPage.isEmpty()){
                System.out.println("(No users available!)");
                break;
            }

            int totalPages = (totalUsers + this.pageSize - 1) / this.pageSize;
            if(pageNr >= totalPages){
                pageNr = totalPages - 1;
                continue;
            }
            usersOnPage.forEach(System.out::println);
            int truePageNr = pageNr + 1;
            System.out.println("Pagina " + truePageNr + " / " + totalPages);


            System.out.print("Press N for next, P for previous, Q for quit: ");
            String cmd = this.scanner.nextLine().trim();
            if(cmd.equals("N")){
                if(pageNr + 1 < totalPages){
                    pageNr++;
                }
                else {
                    System.out.println("This is the last page!");
                }
            }
            else if(cmd.equals("P")){
                    if(pageNr > 0){
                        pageNr--;
                    }
                    else{
                        System.out.println("This is the first page!");
                    }
                }
            else if(cmd.equals("Q")){
                return;
            }
            else{
                System.out.print("Invalid command!");
            }
        }
    }

    // Browsing users and friends
    private void uiBrowseUsers(){
        browse(u -> userService.findUsersOnPage(u, this.pageSize));
    }

    private void uiBrowseFriends(){
        System.out.print("Enter user id to find their friends: ");
        long id = Long.parseLong(scanner.nextLine().trim());
        browse(u -> friendshipService.findFriendsOnPage(id, u, this.pageSize));
    }

    private void uiAddUser() {
        try {
            System.out.print("Enter first name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("Enter last name: ");
            String lastName = scanner.nextLine().trim();

            long userId = userService.addUser(firstName, lastName);
            System.out.println("User added successfully with id " + userId + " !");

        } catch (ValidationException | ServiceException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void uiUpdateUser() {
        try {
            System.out.print("Enter the ID of the user you want to update: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Enter new first name: ");
            String firstName = scanner.nextLine().trim();
            System.out.print("Enter new last name: ");
            String lastName = scanner.nextLine().trim();

            userService.updateUser(id, firstName, lastName);
            System.out.println("User updated successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be numeric!");
        } catch (ValidationException | ServiceException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void uiRemoveUser() {
        try {
            System.out.print("Enter the ID of the user to remove: ");
            Long id = Long.parseLong(scanner.nextLine().trim());
            userService.removeUser(id);
            System.out.println("User removed successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be numeric!");
        } catch (ServiceException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void uiShowAllUsers() {
        System.out.println("\n--- Users List ---");

        List<User> users = StreamSupport.stream(userService.getAllUsers().spliterator(), false).toList();

        if (users.isEmpty()) {
            System.out.println("(No registered users)");
        } else {
            // Replaced the main for loop with .forEach()
            users.forEach(user -> {
                // Replaced the inner for loop with a stream mapping and joining
                String friendsList = friendshipService.getFriends(user.getId()).stream()
                        .map(friend -> friend.getFirstName() + " " + friend.getLastName() + " (ID: " + friend.getId() + ")")
                        .collect(Collectors.joining(", "));

                System.out.println(user.toString() + " | Friends: [" + friendsList + "]");
            });
        }
    }

    private void uiShowAllUsersWithGivenName() {
        System.out.print("Last name (empty to skip): ");
        String lastName = scanner.nextLine().trim();
        System.out.print("First name starts with (empty to skip): ");
        String prefix = scanner.nextLine().trim();

        Predicate<User> filter = u -> true;
        if (!lastName.isBlank()) {
            filter = filter.and(UserCriteria.byLastName(lastName));
        }
        if (!prefix.isBlank()) {
            filter = filter.and(UserCriteria.nameStartsWith(prefix));
        }

        List<User> found = userService.findAll(filter);
        if (found.isEmpty()) {
            System.out.println("No users found.");
        } else {
            // Uses Method Reference (1)
            found.forEach(System.out::println);
        }
    }

    // --- Friendship Actions ---

    private void uiAddFriendship() {
        try {
            System.out.print("Enter first user ID: ");
            Long id1 = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Enter second user ID: ");
            Long id2 = Long.parseLong(scanner.nextLine().trim());

            friendshipService.createFriendship(id1, id2);
            System.out.println("Friendship created successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: IDs must be numeric values!");
        } catch (ValidationException | ServiceException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void uiRemoveFriendshipById() {
        try {
            System.out.print("Enter first user ID: ");
            Long id1 = Long.parseLong(scanner.nextLine().trim());
            System.out.print("Enter second user ID: ");
            Long id2 = Long.parseLong(scanner.nextLine().trim());

            friendshipService.deleteFriendship(id1, id2);
            System.out.println("Friendship removed successfully!");
        } catch (NumberFormatException e) {
            System.out.println("Error: ID must be numeric!");
        } catch (ServiceException | IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void uiShowAllFriendships() {
        System.out.println("\n--- Friendships List ---");

        List<Friendship> friendships = StreamSupport.stream(friendshipService.getAllFriendships().spliterator(), false).toList();

        if (friendships.isEmpty()) {
            System.out.println("(No registered friendships)");
        } else {
            // Replaced the for loop with .forEach and a Method Reference (2)
            friendships.forEach(System.out::println);
        }
    }

    // --- Network Statistics ---

    private void uiShowNumberOfCommunities() {
        int count = friendshipService.getNumberOfCommunities();
        System.out.println("Total number of communities (connected components): " + count);
    }

    private void uiShowMostSociableCommunity() {
        List<User> community = friendshipService.getMostSociableCommunity();
        if (community.isEmpty()) {
            System.out.println("The network is empty.");
            return;
        }

        System.out.println("Most sociable community (longest path):");

        // Replaced the for loop with a Stream and a Method Reference (3 & 4)
        community.stream()
                .map(u -> "- " + u.getFirstName() + " " + u.getLastName() + " (ID: " + u.getId() + ")")
                .forEach(System.out::println);
    }
}