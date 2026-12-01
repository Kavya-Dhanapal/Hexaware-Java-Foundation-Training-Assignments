import java.util.HashSet;
import java.util.Set;

// Marker interface: it has no methods.
interface Auditable { }

// Functional interface: it has exactly one abstract method.
@FunctionalInterface
interface CustomerAction {
    void perform(Customer customer);
}

// Interface with a default method and a static method.
interface Notifier {
    default void sendMessage(String message) {
        System.out.println("Notification: " + message);
    }

    static void showNotificationInfo() {
        System.out.println("Notifier supports email and SMS notifications.");
    }
}

class EmailNotifier implements Notifier {
    public void sendEmail(String email) {
        System.out.println("Email sent to: " + email);
    }
}

class SmsNotifier implements Notifier {
    public void sendSms(String phone) {
        System.out.println("SMS sent to: " + phone);
    }
}

// Customers are equal when their normalised email addresses are equal.
class Customer implements Auditable {
    private final String name;
    private final String email;
    private final String phone;

    public Customer(String name, String email, String phone) {
        this.name = name;
        this.email = email.trim().toLowerCase();
        this.phone = phone;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Customer other = (Customer) obj;
        return email.equals(other.email);
    }

    @Override
    public int hashCode() {
        return email.hashCode();
    }

    @Override
    public String toString() {
        return "Customer{name='" + name + "', email='" + email
                + "', phone='" + phone + "'}";
    }
}

// Record version: Java generates equals(), hashCode() and toString().
record CustomerRecord(String email) {
    public CustomerRecord {
        email = email.trim().toLowerCase();
    }
}

public class CustomerMasterDemo {

    public static String cleanEmail(String email) {
        return email.trim().toLowerCase();
    }

    public static void splitFullName(String fullName) {
        String[] parts = fullName.trim().split("\\s+", 2);
        String firstName = parts[0];
        String lastName = parts.length > 1 ? parts[1] : "";
        System.out.println("First name: " + firstName);
        System.out.println("Last name: " + lastName);
    }

    public static String maskPhone(String phone) {
        String cleanedPhone = phone.trim();
        if (cleanedPhone.length() <= 4) return cleanedPhone;
        return "XXXXXX" + cleanedPhone.substring(cleanedPhone.length() - 4);
    }

    public static void main(String[] args) {
        System.out.println("1. CUSTOMER DUPLICATE REMOVAL");

        Customer customer1 = new Customer("Asha", " ASHA@GMAIL.COM ", "9876543210");
        Customer customer2 = new Customer("Asha Kumar", "asha@gmail.com", "9876500000");
        Customer customer3 = new Customer("Ravi", "ravi@gmail.com", "9123456780");

        Set<Customer> customers = new HashSet<>();
        customers.add(customer1);
        customers.add(customer2);
        customers.add(customer3);

        System.out.println("Number of records received: 3");
        System.out.println("Number of unique customers: " + customers.size());
        System.out.println("Unique customer records:");
        for (Customer customer : customers) {
            System.out.println(customer);
        }

        System.out.println("\n2. RECORD VERSION");
        CustomerRecord record1 = new CustomerRecord(" ASHA@GMAIL.COM ");
        CustomerRecord record2 = new CustomerRecord("asha@gmail.com");
        System.out.println("Record 1: " + record1);
        System.out.println("Record 2: " + record2);
        System.out.println("Are the records equal? " + record1.equals(record2));
        System.out.println("Record hash codes are equal? "
                + (record1.hashCode() == record2.hashCode()));

        System.out.println("\n3. STRING CLEANING");
        String rawEmail = "  KAVYA@GMAIL.COM  ";
        System.out.println("Original email: '" + rawEmail + "'");
        System.out.println("Cleaned email: " + cleanEmail(rawEmail));
        splitFullName("  Kavya Dhanapal  ");
        System.out.println("Masked phone: " + maskPhone("9876543210"));

        System.out.println("\n4. STRING IMMUTABILITY AND STRING POOL");
        String original = "Hello";
        String changed = original.concat(" Java");
        System.out.println("Original string: " + original);
        System.out.println("After concat: " + changed);

        String first = "Java";
        String second = "Java";
        String third = new String("Java");
        System.out.println("first == second: " + (first == second));
        System.out.println("first == third: " + (first == third));
        System.out.println("first.equals(third): " + first.equals(third));

        System.out.println("\n5. NOTIFIER INTERFACE");
        EmailNotifier emailNotifier = new EmailNotifier();
        emailNotifier.sendEmail("asha@gmail.com");
        emailNotifier.sendMessage("Your customer profile was updated.");

        SmsNotifier smsNotifier = new SmsNotifier();
        smsNotifier.sendSms("9876543210");
        smsNotifier.sendMessage("Your account is active.");
        Notifier.showNotificationInfo();

        System.out.println("\n6. MARKER INTERFACE");
        if (customer1 instanceof Auditable) {
            System.out.println("Customer can be included in an audit.");
        }

        System.out.println("\n7. FUNCTIONAL INTERFACE");
        CustomerAction action = customer ->
                System.out.println("Processing customer: " + customer.getName());
        action.perform(customer1);
    }
}
