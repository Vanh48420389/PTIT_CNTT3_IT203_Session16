import java.util.*;

// --- 1. Entity Classes ---

class Pet {
    private String id;
    private String name;
    private String species;

    public Pet(String id, String name, String species) {
        this.id = id;
        this.name = name;
        this.species = species;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getSpecies() { return species; }

    @Override
    public String toString() {
        return "Pet[ID=" + id + ", Name=" + name + ", Species=" + species + "]";
    }
}

class Customer {
    private String customerId;
    private String name;
    private String phoneNumber;

    public Customer(String customerId, String name, String phoneNumber) {
        this.customerId = customerId;
        this.name = name;
        this.phoneNumber = phoneNumber;
    }

    public String getCustomerId() { return customerId; }
    public String getPhoneNumber() { return phoneNumber; }

    @Override
    public String toString() {
        return "Customer[ID=" + customerId + ", Name=" + name + ", Phone=" + phoneNumber + "]";
    }
}

// --- 2. Action Log Helper ---

class ActionLog {
    enum ActionType { ADD_PET, REMOVE_PET }

    private ActionType type;
    private Pet pet;

    public ActionLog(ActionType type, Pet pet) {
        this.type = type;
        this.pet = pet;
    }

    public ActionType getType() { return type; }
    public Pet getPet() { return pet; }

    @Override
    public String toString() {
        return "Action: " + type + " - " + pet.getName();
    }
}

// --- 3. Main Application Controller ---

public class mini_project {

    // Technical Constraints Implementation using Generics
    // 3.1. List for Pet Inventory
    private List<Pet> petInventory = new ArrayList<>();

    // 3.2. Map for Loyal Customers (ID as Key for quick lookup)
    // We could use Set, but Map is better for "Tra cứu nhanh bằng mã"
    private Map<String, Customer> customerDatabase = new HashMap<>();

    // To ensure unique phone numbers, we keep a separate Set
    private Set<String> registeredPhones = new HashSet<>();

    // 3.3. Queue for Spa Service (FIFO)
    private Queue<Pet> spaWaitingList = new LinkedList<>();

    // 3.4. Stack for Action History (LIFO)
    private Stack<ActionLog> actionHistory = new Stack<>();

    private Scanner scanner = new Scanner(System.in);

    // --- Core Functions ---

    // 3.1. Pet Inventory Management
    private void addPet() {
        System.out.print("Enter Pet ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter Pet Name: ");
        String name = scanner.nextLine();
        System.out.print("Enter Pet Species (Dog/Cat/etc): ");
        String species = scanner.nextLine();

        Pet newPet = new Pet(id, name, species);
        petInventory.add(newPet);
        actionHistory.push(new ActionLog(ActionLog.ActionType.ADD_PET, newPet));
        System.out.println("-> Pet added successfully!");
    }

    private void displayPets() {
        System.out.println("--- Pet Inventory ---");
        if (petInventory.isEmpty()) {
            System.out.println("Inventory is empty.");
            return;
        }
        for (Pet p : petInventory) {
            System.out.println(p);
        }
    }

    private void searchPet() {
        System.out.print("Enter Pet ID to search: ");
        String searchId = scanner.nextLine();
        boolean found = false;
        for (Pet p : petInventory) {
            if (p.getId().equals(searchId)) {
                System.out.println("-> Found: " + p);
                found = true;
                break;
            }
        }
        if (!found) System.out.println("-> Pet not found.");
    }

    private void sellPet() {
        System.out.print("Enter Pet ID to sell/remove: ");
        String removeId = scanner.nextLine();
        Pet petToRemove = null;

        for (Pet p : petInventory) {
            if (p.getId().equals(removeId)) {
                petToRemove = p;
                break;
            }
        }

        if (petToRemove != null) {
            petInventory.remove(petToRemove);
            actionHistory.push(new ActionLog(ActionLog.ActionType.REMOVE_PET, petToRemove));
            System.out.println("-> Pet " + petToRemove.getName() + " sold/removed.");
        } else {
            System.out.println("-> Pet ID not found.");
        }
    }

    // 3.2. Customer Management
    private void registerCustomer() {
        System.out.print("Enter Customer ID: ");
        String id = scanner.nextLine();
        if (customerDatabase.containsKey(id)) {
            System.out.println("-> Error: Customer ID already exists.");
            return;
        }

        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine();
        if (registeredPhones.contains(phone)) {
            System.out.println("-> Error: Phone number already registered.");
            return;
        }

        System.out.print("Enter Customer Name: ");
        String name = scanner.nextLine();

        Customer newCustomer = new Customer(id, name, phone);
        customerDatabase.put(id, newCustomer);
        registeredPhones.add(phone);
        System.out.println("-> Customer registered successfully!");
    }

    private void lookupCustomer() {
        System.out.print("Enter Customer ID to lookup: ");
        String id = scanner.nextLine();
        Customer c = customerDatabase.get(id);
        if (c != null) {
            System.out.println("-> Customer found: " + c + " (Eligible for discount!)");
        } else {
            System.out.println("-> Customer not found.");
        }
    }

    // 3.3. Spa Service Management
    private void addToSpaQueue() {
        System.out.print("Enter Pet Name for Spa: ");
        String name = scanner.nextLine();
        // For simplicity, we just create a temporary Pet object for the queue
        Pet spaPet = new Pet("SPA-" + System.currentTimeMillis() % 1000, name, "Unknown");
        spaWaitingList.offer(spaPet);
        System.out.println("-> " + name + " added to the Spa waiting list.");
    }

    private void processSpaService() {
        if (spaWaitingList.isEmpty()) {
            System.out.println("-> Spa queue is empty.");
        } else {
            Pet serving = spaWaitingList.poll();
            System.out.println("-> Now serving at Spa: " + serving.getName());
        }
    }

    // 3.4. Activity Log
    private void undoLastAction() {
        if (actionHistory.isEmpty()) {
            System.out.println("-> No actions to undo.");
            return;
        }

        ActionLog lastAction = actionHistory.pop();
        if (lastAction.getType() == ActionLog.ActionType.ADD_PET) {
            // Undo ADD -> Remove it
            petInventory.remove(lastAction.getPet());
            System.out.println("-> Undid ADD: Removed " + lastAction.getPet().getName() + " from inventory.");
        } else if (lastAction.getType() == ActionLog.ActionType.REMOVE_PET) {
            // Undo REMOVE -> Add it back
            petInventory.add(lastAction.getPet());
            System.out.println("-> Undid REMOVE: Restored " + lastAction.getPet().getName() + " to inventory.");
        }
    }

    // --- Main Menu ---
    public void start() {
        int choice;
        do {
            System.out.println("\n=== PET KINGDOM MANAGEMENT SYSTEM ===");
            System.out.println("1. Add new Pet");
            System.out.println("2. Display Pet Inventory");
            System.out.println("3. Search Pet by ID");
            System.out.println("4. Sell/Remove Pet");
            System.out.println("5. Register Loyal Customer");
            System.out.println("6. Lookup Customer");
            System.out.println("7. Receive Pet for Spa (Queue)");
            System.out.println("8. Process Spa Service (Dequeue)");
            System.out.println("9. Undo Last Pet Action");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");

            try {
                choice = Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                choice = -1;
            }

            switch (choice) {
                case 1: addPet(); break;
                case 2: displayPets(); break;
                case 3: searchPet(); break;
                case 4: sellPet(); break;
                case 5: registerCustomer(); break;
                case 6: lookupCustomer(); break;
                case 7: addToSpaQueue(); break;
                case 8: processSpaService(); break;
                case 9: undoLastAction(); break;
                case 0: System.out.println("Exiting system..."); break;
                default: System.out.println("Invalid choice. Please try again.");
            }
        } while (choice != 0);
    }

    public static void main(String[] args) {
        mini_project app = new mini_project();
        app.start();
    }
}