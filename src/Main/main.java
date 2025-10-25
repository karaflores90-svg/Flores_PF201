 package Main;

import Config.config;
import java.util.*;

public class main {

    // ==== VIEW METHODS ====
    public static void viewAdopters() {
        String sql = "SELECT * FROM tbl_adopters";
        String[] headers = {"ID", "Name", "Phone", "Address", "Roles"};
        String[] cols = {"a_id", "a_name", "a_phone", "a_address", "roles"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    public static void viewPets() {
        String sql = "SELECT * FROM tbl_pet";
        String[] headers = {"ID", "Name", "Type", "Breed", "Age", "Status", "Giver Id"};
        String[] cols = {"p_id", "p_name", "p_type", "p_breed", "p_age", "p_status", "giver_id"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    public static void viewAdoption() {
        String sql = "SELECT * FROM tbl_adoption";
        String[] headers = {"ID", "Pet ID", "Adopter ID", "Adoption Date", "Status"};
        String[] cols = {"ad_id", "pet_id", "adopt_id", "ad_date", "ad_status"};
        config con = new config();
        con.viewRecords(sql, headers, cols);
    }

    // ==== MAIN METHOD ====
    public static void main(String[] args) {
        config con = new config();
        con.connectDB();
        Scanner sc = new Scanner(System.in);
        int choice;
        char cont;

        do {
            System.out.println("===== DOG SHELTER ADOPTION LOGIN SYSTEM =====");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("3. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Email: ");
                    String em = sc.next();
                    System.out.print("Enter Password: ");
                    String pas = sc.next();
                    
                   String hashedPass = config.hashPassword(pas);
                    
                    String qry = "SELECT * FROM tbl_users WHERE u_email = ? AND u_pass = ?";
                    java.util.List<Map<String, Object>> result = con.fetchRecords(qry, em, hashedPass);

                    if (result.isEmpty()) {
                        System.out.println("INVALID CREDENTIALS!");
                    } else {
                        Map<String, Object> user = result.get(0);
                        String stat = user.get("u_status").toString();
                        String type = user.get("u_role").toString();

                        if (stat.equalsIgnoreCase("Pending")) {
                            System.out.println("Account is Pending. Contact the Admin!");
                        } else {
                            System.out.println("\n LOGIN SUCCESS! Welcome, " + user.get("u_name"));
                            if (type.equalsIgnoreCase("Admin")) {
                                adminDashboard(con, sc);
                            } else {
                                shelterDashboard(con, sc);
                            }
                        }
                    }
                    break;

                case 2:
                    System.out.print("Enter Name: ");
                    String name = sc.next();
                    System.out.print("Enter Email: ");
                    String email = sc.next();

                    while (true) {
                        String checkEmail = "SELECT * FROM tbl_users WHERE u_email = ?";
                        List<Map<String, Object>> exists = con.fetchRecords(checkEmail, email);
                        if (exists.isEmpty()) break;
                        System.out.print("Email already exists, enter another: ");
                        email = sc.next();
                    }

                    System.out.print("Enter User Type (1 - Admin / 2 - Adopters): ");
                    int t = sc.nextInt();
                    String tp = (t == 1) ? "Admin" : "Adopters";

                    System.out.print("Enter Password: ");
                    String pass = sc.next();
                    
                    String hashed = config.hashPassword(pass);
                    
                    String insert = "INSERT INTO tbl_users(u_name, u_email, u_role, u_status, u_pass) VALUES (?, ?, ?, ?, ?)";
                    con.addRecord(insert, name, email, tp, "Pending", hashed );
                    System.out.println("Registration successful! Wait for Admin approval.");
                    break;

                case 3:
                    System.out.println("Exiting system...");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nReturn to login menu? (Y/N): ");
            cont = sc.next().charAt(0);

        } while (cont == 'Y' || cont == 'y');

        sc.close();
    }

    // ==== ADMIN DASHBOARD ====
    public static void adminDashboard(config con, Scanner inp) {
        char cont;
        do {
            System.out.println("\n===== ADMIN DASHBOARD =====");
            System.out.println("1. Approve Users");
            System.out.println("2. View Users");
            System.out.println("3. Adoption System");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int act = inp.nextInt();

            switch (act) {
                case 1:
                    String query = "SELECT * FROM tbl_users";
                    String[] h = {"ID", "Name", "Email", "Role", "Status"};
                    String[] c = {"u_id", "u_name", "u_email", "u_role", "u_status"};
                    con.viewRecords(query, h, c);
                    System.out.print("Enter user ID to approve: ");
                    int id = inp.nextInt();
                    String sql = "UPDATE tbl_users SET u_status=? WHERE u_id=?";
                    con.updateRecord(sql, "Approved", id);
                    System.out.println("User approved successfully!");
                    break;

                case 2:
                    String vquery = "SELECT * FROM tbl_users";
                    String[] vh = {"ID", "Name", "Email", "Role", "Status"};
                    String[] vc = {"u_id", "u_name", "u_email", "u_role", "u_status"};
                    con.viewRecords(vquery, vh, vc);
                    break;

                case 3:
                    shelterDashboard(con, inp);
                    break;

                case 4:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nReturn to Admin Dashboard? (Y/N): ");
            cont = inp.next().charAt(0);
        } while (cont == 'Y' || cont == 'y');
    }

    // ==== SHELTER SYSTEM DASHBOARD ====
    public static void shelterDashboard(config con, Scanner inp) {
        char cont;
        do {
            System.out.println("\n===== DOG SHELTER ADOPTION SYSTEM =====");
            System.out.println("1. Adopters");
            System.out.println("2. Pets");
            System.out.println("3. Adoption Records");
            System.out.println("4. Logout");
            System.out.print("Enter choice: ");
            int action = inp.nextInt();
            inp.nextLine();

            switch (action) {
                case 1:
                    adopterMenu(con, inp);
                    break;
                case 2:
                    petMenu(con, inp);
                    break;
                case 3:
                    adoptionMenu(con, inp);
                    break;
                case 4:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nReturn to Shelter Dashboard? (Y/N): ");
            cont = inp.next().charAt(0);
        } while (cont == 'Y' || cont == 'y');
    }

    // ==== ADOPTERS MENU ====
    public static void adopterMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== ADOPTERS MENU =====");
            System.out.println("1. Add Adopter");
            System.out.println("2. View Adopters");
            System.out.println("3. Update Adopters");
            System.out.println("4. Delete Adopter");
            System.out.println("5. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Name: ");
                    String name = inp.nextLine();
                    System.out.print("Enter Phone: ");
                    String phone = inp.nextLine();
                    System.out.print("Enter Address: ");
                    String addr = inp.nextLine();
                    System.out.print("Enter Role: ");
                    String role = inp.nextLine();

                    String sql = "INSERT INTO tbl_adopters(a_name, a_phone, a_address, roles) VALUES (?, ?, ?, ?)";
                    con.addRecord(sql, name, phone, addr, role);
                    break;
                case 2:
                    viewAdopters();
                    break;
                case 3:
                    viewAdopters();
                    System.out.print("Enter ID to update: ");
                    int id = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Name: ");
                    String nme = inp.nextLine();
                    System.out.print("Enter New Phone: ");
                    String ph = inp.nextLine();
                    System.out.print("Enter New Address: ");
                    String add = inp.nextLine();
                    System.out.print("Enter New Role: ");
                    String rl = inp.nextLine();

                    sql = "UPDATE tbl_adopters SET a_name=?, a_phone=?, a_address=?, roles=? WHERE a_id=?";
                    con.updateRecord(sql, nme, ph, add, rl, id);
                    break;
                case 4:
                    viewAdopters();
                    System.out.print("Enter ID to delete: ");
                    int IDdel = inp.nextInt();
                    sql = "DELETE FROM tbl_adopters WHERE a_id=?";
                    con.deleteRecord(sql, IDdel);
                    break;
                case 5:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Adopter Menu? (Y/N): ");
            sub = inp.next().charAt(0);
        } while (sub == 'Y' || sub == 'y');
    }

    // ==== PETS MENU ====
    public static void petMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== PETS MENU =====");
            System.out.println("1. Add Pet");
            System.out.println("2. View Pets");
            System.out.println("3. Update Pet");
            System.out.println("4. Delete Pet");
            System.out.println("5. View Adopters");
            System.out.println("6. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Name: ");
                    String nm = inp.nextLine();
                    System.out.print("Enter Type: ");
                    String ty = inp.nextLine();
                    System.out.print("Enter Breed: ");
                    String br = inp.nextLine();
                    System.out.print("Enter Age: ");
                    int age = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter Status: ");
                    String stat = inp.nextLine();
                    System.out.print("Enter Giver ID: ");
                    int gid = inp.nextInt();

                    String sql = "INSERT INTO tbl_pet(p_name, p_type, p_breed, p_age, p_status, giver_id) VALUES (?, ?, ?, ?, ?, ?)";
                    con.addRecord(sql, nm, ty, br, age, stat, gid);
                    break;
                case 2:
                    viewPets();
                    break;
                case 3:
                    viewPets();
                    System.out.print("Enter Pet ID to update: ");
                    int pid = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Name: ");
                    String np = inp.nextLine();
                    System.out.print("Enter New Type: ");
                    String nt = inp.nextLine();
                    System.out.print("Enter New Breed: ");
                    String nb = inp.nextLine();
                    System.out.print("Enter New Age: ");
                    int na = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Status: ");
                    String ns = inp.nextLine();
                    System.out.print("Enter New Giver ID: ");
                    int ng = inp.nextInt();

                    sql = "UPDATE tbl_pet SET p_name=?, p_type=?, p_breed=?, p_age=?, p_status=?, giver_id=? WHERE p_id=?";
                    con.updateRecord(sql, np, nt, nb, na, ns, ng, pid);
                    break;
                case 4:
                    viewPets();
                    System.out.print("Enter Pet ID to delete: ");
                    int del = inp.nextInt();
                    sql = "DELETE FROM tbl_pet WHERE p_id=?";
                    con.deleteRecord(sql, del);
                    break;
                case 5:
                    viewAdopters(); 
                    break;
                case 6:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Pet Menu? (Y/N): ");
            sub = inp.next().charAt(0);
        } while (sub == 'Y' || sub == 'y');
    }

    // ==== ADOPTION MENU ====
    public static void adoptionMenu(config con, Scanner inp) {
        char sub;
        do {
            System.out.println("\n===== ADOPTION MENU =====");
            System.out.println("1. Add Adoption");
            System.out.println("2. View Adoptions");
            System.out.println("3. Update Adoption");
            System.out.println("4. Delete Adoption");
            System.out.println("5. View Adopters");
            System.out.println("6. View Pets");
            System.out.println("7. Back");
            System.out.print("Enter choice: ");
            int ch = inp.nextInt();
            inp.nextLine();

            switch (ch) {
                case 1:
                    System.out.print("Enter Pet ID: ");
                    int petId = inp.nextInt();
                    System.out.print("Enter Adopter ID: ");
                    int adoptId = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter Date: ");
                    String date = inp.nextLine();
                    System.out.print("Enter Status (Pending/Approved/Cancelled): ");
                    String stat = inp.nextLine();

                    String sql = "INSERT INTO tbl_adoption(pet_id, adopt_id, ad_date, ad_status) VALUES (?, ?, ?, ?)";
                    con.addRecord(sql, petId, adoptId, date, stat);

                    if (stat.equalsIgnoreCase("Approved")) {
                        String petUpdate = "UPDATE tbl_pet SET p_status=? WHERE p_id=?";
                        con.updateRecord(petUpdate, "Adopted", petId);
                    }
                    break;
                case 2:
                    viewAdoption();
                    break;
                case 3:
                    viewAdoption();
                    System.out.print("Enter Adoption ID: ");
                    int id = inp.nextInt();
                    inp.nextLine();
                    System.out.print("Enter New Status: ");
                    String ns = inp.nextLine();

                    sql = "UPDATE tbl_adoption SET ad_status=? WHERE ad_id=?";
                    con.updateRecord(sql, ns, id);

                    if (ns.equalsIgnoreCase("Approved")) {
                        String petUpdate = "UPDATE tbl_pet SET p_status='Adopted' WHERE p_id=("
                                + "SELECT pet_id FROM tbl_adoption WHERE ad_id=?)";
                        con.updateRecord(petUpdate, id);
                    }
                    break;
                case 4:
                    viewAdoption();
                    System.out.print("Enter Adoption ID to delete: ");
                    int del = inp.nextInt();
                    sql = "DELETE FROM tbl_adoption WHERE ad_id=?";
                    con.deleteRecord(sql, del);
                    break;
                case 5:
                    viewAdopters(); 
                    break;
                case 6:
                    viewPets();
                    break;
                case 7:
                    return;
                default:
                    System.out.println("Invalid choice!");
            }

            System.out.print("\nContinue in Adoption Menu? (Y/N): ");
            sub = inp.next().charAt(0);
        } while (sub == 'Y' || sub == 'y');
    }
}

