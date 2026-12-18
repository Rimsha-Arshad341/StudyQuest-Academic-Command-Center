package studyquest;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Properties;

// Reads and writes the local files (accounts and student data).
// Everything is stored in the user's home folder, no database or internet is needed.
public class DataStore {

    private static final Path ROOT = Paths.get(System.getProperty("user.home"), ".studyquest-rebuilt");
    private static final Path ACCOUNTS_FILE = ROOT.resolve("accounts.properties");

    private static Properties loadAccounts() {
        Properties accounts = new Properties();
        if (Files.exists(ACCOUNTS_FILE)) {
            try (Reader reader = Files.newBufferedReader(ACCOUNTS_FILE)) {
                accounts.load(reader);
            } catch (Exception e) {
                // if the file cannot be read we just start with empty accounts
            }
        }
        return accounts;
    }

    public static boolean accountExists(String name) {
        return loadAccounts().containsKey(name);
    }

    public static boolean checkLogin(String name, String password) {
        if (name.isBlank()) {
            return false;
        }
        return Objects.equals(loadAccounts().getProperty(name), password);
    }

    public static void saveAccount(String name, String password) throws IOException {
        Files.createDirectories(ROOT);
        Properties accounts = loadAccounts();
        accounts.setProperty(name, password);
        try (Writer writer = Files.newBufferedWriter(ACCOUNTS_FILE)) {
            accounts.store(writer, "StudyQuest demo accounts");
        }
    }

    public static Student loadStudent(String name) {
        Path file = ROOT.resolve(name + ".dat");
        if (Files.exists(file)) {
            try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(file))) {
                Student student = (Student) in.readObject();
                student.fixMissingValues();
                return student;
            } catch (Exception e) {
                // damaged file: start with a fresh student below
            }
        }
        Student fresh = new Student(name);
        fresh.fixMissingValues();
        return fresh;
    }

    public static void saveStudent(Student student) throws IOException {
        Files.createDirectories(ROOT);
        Path file = ROOT.resolve(student.username + ".dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject(student);
        }
    }
}
