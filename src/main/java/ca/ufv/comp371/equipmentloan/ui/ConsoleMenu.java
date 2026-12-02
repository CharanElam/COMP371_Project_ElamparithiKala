package ca.ufv.comp371.equipmentloan.ui;

import java.util.List;
import java.util.Scanner;

import ca.ufv.comp371.equipmentloan.domain.EquipmentItem;
import ca.ufv.comp371.equipmentloan.domain.EquipmentType;
import ca.ufv.comp371.equipmentloan.domain.Loan;
import ca.ufv.comp371.equipmentloan.repository.RepositoryException;
import ca.ufv.comp371.equipmentloan.service.EquipmentService;
import ca.ufv.comp371.equipmentloan.service.LoanService;

/*
PRESENTATION layer: reads input, calls the services and prints results.
It contains no business rules and no database code.
GRASP Controller: forwards each menu choice to the right service.
*/
public class ConsoleMenu {
    private final Scanner scanner;
    private final LoanService loanService;
    private final EquipmentService equipmentService;

    public ConsoleMenu(Scanner scanner, LoanService loanService, EquipmentService equipmentService) {
        this.scanner = scanner;
        this.loanService = loanService;
        this.equipmentService = equipmentService;
    }

    public void run() {
        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("=== Equipment Loan System ===");
            System.out.println("1. Search available equipment   (Student)");
            System.out.println("2. Request a loan               (Student)");
            System.out.println("3. Check out equipment          (Lab Staff)");
            System.out.println("4. Return equipment             (Lab Staff)");
            System.out.println("5. Add new equipment item       (Lab Staff)");
            System.out.println("0. Exit");
            String choice = ask("Choose: ");
            try {
                switch (choice) {
                    case "1":
                        searchAvailable();
                        break;
                    case "2":
                        requestLoan();
                        break;
                    case "3":
                        checkOut();
                        break;
                    case "4":
                        returnItem();
                        break;
                    case "5":
                        addItem();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Please choose 0 to 5.");
                }
            } catch (IllegalArgumentException | IllegalStateException | RepositoryException ex) {
                System.out.println("Could not complete: " + ex.getMessage());
            }
        }
        System.out.println("Goodbye.");
    }

    private void searchAvailable() {
        List<EquipmentType> types = equipmentService.listTypes();
        List<EquipmentItem> items = equipmentService.searchAvailable();
        if (items.isEmpty()) {
            System.out.println("No equipment is available right now.");
            return;
        }
        System.out.println("Available equipment:");
        for (EquipmentItem item : items) {
            System.out.println("  " + item.getItemID() + "  " + typeName(types, item.getTypeID()));
        }
    }

    private void requestLoan() {
        String studentID = ask("Student ID: ");
        EquipmentType type = chooseType();
        Loan loan = loanService.requestLoan(studentID, type.getTypeID());
        if (loan.getRejectionReason() != null) {
            System.out.println("Request rejected: " + loan.getRejectionReason()
                    + " (loan " + loan.getLoanID() + ")");
        } else {
            System.out.println("Loan approved. Loan ID: " + loan.getLoanID()
                    + ". Item " + loan.getItemID() + " is reserved; collect it from Lab Staff.");
        }
    }

    private void checkOut() {
        Loan loan = loanService.checkOut(ask("Loan ID: "));
        System.out.println("Checked out item " + loan.getItemID() + ". Due date: " + loan.getDueDate());
    }

    private void returnItem() {
        Loan loan = loanService.returnItem(ask("Loan ID: "));
        System.out.println("Returned item " + loan.getItemID() + " on " + loan.getReturnDate() + ".");
    }

    private void addItem() {
        String itemID = ask("New item ID: ");
        EquipmentType type = chooseType();
        EquipmentItem item = equipmentService.addEquipmentItem(itemID, type.getTypeID());
        System.out.println("Added item " + item.getItemID() + " (" + type.getName() + ") as Available.");
    }

    // helpers
    private EquipmentType chooseType() {
        List<EquipmentType> types = equipmentService.listTypes();
        if (types.isEmpty()) {
            throw new IllegalStateException("No equipment types exist");
        }
        for (int i = 0; i < types.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + types.get(i).getName());
        }
        String text = ask("Equipment type number: ");
        try {
            int number = Integer.parseInt(text);
            if (number >= 1 && number <= types.size()) {
                return types.get(number - 1);
            }
        } catch (NumberFormatException ex) {
            // falls through to the error below
        }
        throw new IllegalArgumentException("Please enter a number from the list");
    }

    private String typeName(List<EquipmentType> types, String typeID) {
        for (EquipmentType type : types) {
            if (type.getTypeID().equals(typeID)) {
                return type.getName();
            }
        }
        return typeID;
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}