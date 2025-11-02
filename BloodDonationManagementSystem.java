import java.io.*;
import java.util.*;

class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    protected String name;
    protected int age;
    protected String bloodGroup;

    public void inputData() {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Name: ");
        name = sc.nextLine();
        System.out.print("Enter Age: ");
        age = sc.nextInt();
        sc.nextLine(); // consume newline
        System.out.print("Enter Blood Group: ");
        bloodGroup = sc.nextLine();
    }

    public void displayData() {
        System.out.println("Name: " + name);
        System.out.println("Age: " + age);
        System.out.println("Blood Group: " + bloodGroup);
    }

    public String getBloodGroup() {
        return bloodGroup;
    }
}

class Donor extends Person {
    private static final long serialVersionUID = 1L;
    private String contactNumber;

    public void inputDonorData() {
        super.inputData();
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Contact Number: ");
        contactNumber = sc.nextLine();
    }

    public void displayDonorData() {
        super.displayData();
        System.out.println("Contact Number: " + contactNumber);
        System.out.println("------------------------------");
    }
}

public class BloodDonationManagementSystem {
    static final String FILE_NAME = "donors.dat";

    /**
     * Helper to create an ObjectOutputStream that appends without writing a header
     */
    private static ObjectOutputStream createAppendingOOS(String fileName) throws IOException {
        File f = new File(fileName);
        boolean append = f.exists() && f.length() > 0;
        OutputStream os = new FileOutputStream(f, true);
        if (append) {
            // anonymous subclass that skips header
            return new ObjectOutputStream(os) {
                @Override
                protected void writeStreamHeader() throws IOException {
                    // do not write a header when appending
                }
            };
        } else {
            return new ObjectOutputStream(os);
        }
    }

    public static void addDonor() {
        Donor donor = new Donor();
        donor.inputDonorData();

        try (ObjectOutputStream oos = createAppendingOOS(FILE_NAME)) {
            oos.writeObject(donor);
            System.out.println("Donor added successfully!");
        } catch (IOException e) {
            System.out.println("Error saving donor: " + e.getMessage());
        }
    }

    public static void viewDonors() {
        File f = new File(FILE_NAME);
        if (!f.exists() || f.length() == 0) {
            System.out.println("No donors found.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            while (true) {
                Donor donor = (Donor) ois.readObject();
                donor.displayDonorData();
            }
        } catch (EOFException e) {
            // End of file reached
        } catch (Exception e) {
            System.out.println("No donors found or error reading file: " + e.getMessage());
        }
    }

    public static void searchByBloodGroup(String bg) {
        boolean found = false;
        File f = new File(FILE_NAME);
        if (!f.exists() || f.length() == 0) {
            System.out.println("No donors to search.");
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            while (true) {
                Donor donor = (Donor) ois.readObject();
                if (donor.getBloodGroup().equalsIgnoreCase(bg)) {
                    donor.displayDonorData();
                    found = true;
                }
            }
        } catch (EOFException e) {
            // End of file
        } catch (Exception e) {
            System.out.println("Error searching donors: " + e.getMessage());
        }

        if (!found) {
            System.out.println("No donor found with blood group " + bg);
        }
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int choice;

        while (true) {
            System.out.println("\n=== BLOOD DONATION MANAGEMENT SYSTEM ===");
            System.out.println("1. Register Donor");
            System.out.println("2. View All Donors");
            System.out.println("3. Search by Blood Group");
            System.out.println("4. Exit");
            System.out.print("Enter your choice: ");
            choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1:
                    addDonor();
                    break;
                case 2:
                    viewDonors();
                    break;
                case 3:
                    System.out.print("Enter Blood Group to Search: ");
                    String bg = sc.nextLine();
                    searchByBloodGroup(bg);
                    break;
                case 4:
                    System.out.println("Exiting... Thank you!");
                    System.exit(0);
                    break;
                default:
                    System.out.println("Invalid choice. Try again!");
            }
        }
    }
}
