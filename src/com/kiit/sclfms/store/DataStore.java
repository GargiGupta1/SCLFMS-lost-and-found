package com.kiit.sclfms.store;

import com.kiit.sclfms.model.Item;
import com.kiit.sclfms.model.User;

import java.io.*;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles in-memory storage of users/items and saves/loads them
 * to a local file (sclfms_data.dat) so data survives across runs.
 * This keeps the project self-contained without needing a database
 * server to be installed for a demo/viva.
 */
public class DataStore implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final String FILE_NAME = "sclfms_data.dat";

    private List<User> users = new ArrayList<>();
    private List<Item> items = new ArrayList<>();

    private static DataStore instance;

    private DataStore() { }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    // ---------- User operations ----------

    public boolean registerUser(String fullName, String rollNumber,
                                 String username, String password) {
        if (findUser(username) != null) {
            return false; // username already taken
        }
        users.add(new User(fullName, rollNumber, username, hashPassword(password), false));
        save();
        return true;
    }

    public User findUser(String username) {
        for (User u : users) {
            if (u.getUsername().equalsIgnoreCase(username)) return u;
        }
        return null;
    }

    public User login(String username, String password) {
        User u = findUser(username);
        if (u != null && u.getPassword().equals(hashPassword(password))) {
            return u;
        }
        return null;
    }

    private void seedAdminIfMissing() {
        if (findUser("admin") == null) {
            users.add(new User("Administrator", "-", "admin", hashPassword("admin123"), true));
        }
    }

    // ---------- Item operations ----------

    public Item reportItem(Item.Type type, String description, String category,
                            String location, String date, String reportedBy) {
        Item item = new Item(type, description, category, location, date, reportedBy);
        items.add(item);
        save();
        return item;
    }

    public List<Item> getAllItems() { return items; }

    public List<Item> searchFoundItems(String keyword, String category) {
        List<Item> result = new ArrayList<>();
        for (Item it : items) {
            if (it.getType() != Item.Type.FOUND) continue;
            if (it.getStatus() == Item.Status.RESOLVED) continue;
            boolean matchesKeyword = keyword == null || keyword.isBlank()
                    || it.getDescription().toLowerCase().contains(keyword.toLowerCase())
                    || it.getLocation().toLowerCase().contains(keyword.toLowerCase());
            boolean matchesCategory = category == null || category.equals("All")
                    || it.getCategory().equalsIgnoreCase(category);
            if (matchesKeyword && matchesCategory) {
                result.add(it);
            }
        }
        return result;
    }

    public List<Item> getItemsReportedBy(String username) {
        List<Item> result = new ArrayList<>();
        for (Item it : items) {
            if (it.getReportedBy().equalsIgnoreCase(username)) result.add(it);
        }
        return result;
    }

    public List<Item> getClaimsRaisedBy(String username) {
        List<Item> result = new ArrayList<>();
        for (Item it : items) {
            if (username.equalsIgnoreCase(it.getClaimedBy())) result.add(it);
        }
        return result;
    }

    public List<Item> getPendingClaims() {
        List<Item> result = new ArrayList<>();
        for (Item it : items) {
            if (it.getStatus() == Item.Status.CLAIM_RAISED) result.add(it);
        }
        return result;
    }

    public boolean raiseClaim(int itemId, String claimant) {
        Item item = findItemById(itemId);
        if (item == null || item.getStatus() != Item.Status.PENDING) return false;
        item.setClaimedBy(claimant);
        item.setStatus(Item.Status.CLAIM_RAISED);
        save();
        return true;
    }

    public boolean approveClaim(int itemId) {
        Item item = findItemById(itemId);
        if (item == null || item.getStatus() != Item.Status.CLAIM_RAISED) return false;
        item.setStatus(Item.Status.VERIFIED);
        save();
        return true;
    }

    public boolean rejectClaim(int itemId) {
        Item item = findItemById(itemId);
        if (item == null || item.getStatus() != Item.Status.CLAIM_RAISED) return false;
        item.setClaimedBy(null);
        item.setStatus(Item.Status.PENDING);
        save();
        return true;
    }

    public boolean markResolved(int itemId) {
        Item item = findItemById(itemId);
        if (item == null) return false;
        item.setStatus(Item.Status.RESOLVED);
        save();
        return true;
    }

    public boolean removeListing(int itemId) {
        Item item = findItemById(itemId);
        if (item == null) return false;
        items.remove(item);
        save();
        return true;
    }

    private Item findItemById(int id) {
        for (Item it : items) {
            if (it.getId() == id) return it;
        }
        return null;
    }

    // ---------- Persistence ----------

    public void save() {
        try (ObjectOutputStream oos =
                     new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(this);
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }

    private static DataStore load() {
        File file = new File(FILE_NAME);
        if (file.exists()) {
            try (ObjectInputStream ois =
                         new ObjectInputStream(new FileInputStream(file))) {
                DataStore ds = (DataStore) ois.readObject();
                ds.seedAdminIfMissing();
                return ds;
            } catch (IOException | ClassNotFoundException e) {
                System.err.println("Could not load data, starting fresh: " + e.getMessage());
            }
        }
        DataStore fresh = new DataStore();
        fresh.seedAdminIfMissing();
        return fresh;
    }

    /** Simple SHA-256 hash so passwords aren't stored as plain text. */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            // Fallback (should not normally happen) - not reached in practice.
            return password;
        }
    }
}
