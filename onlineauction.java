import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class AuctionSwingApp extends JFrame {
    Connection con;
    int currentUserId = -1;

    public AuctionSwingApp() {
        setTitle("Online Auction System");
        setSize(400, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(6, 1));

        JButton registerBtn = new JButton("Register");
        JButton loginBtn = new JButton("Login");
        JButton addItemBtn = new JButton("Add Item");
        JButton bidBtn = new JButton("Place Bid");
        JButton viewBidBtn = new JButton("View Highest Bid");
        JButton exitBtn = new JButton("Exit");

        add(registerBtn);
        add(loginBtn);
        add(addItemBtn);
        add(bidBtn);
        add(viewBidBtn);
        add(exitBtn);

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection("jdbc:mysql://localhost:3306/auction_db", "root", "namz19");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "DB Connection Failed: " + e.getMessage());
        }

        registerBtn.addActionListener(e -> registerUser());
        loginBtn.addActionListener(e -> loginUser());
        addItemBtn.addActionListener(e -> addItem());
        bidBtn.addActionListener(e -> placeBid());
        viewBidBtn.addActionListener(e -> viewHighestBid());
        exitBtn.addActionListener(e -> System.exit(0));

        setVisible(true);
    }

    void registerUser() {
        JTextField username = new JTextField();
        JTextField password = new JPasswordField();
        Object[] fields = {"Username:", username, "Password:", password};
        int option = JOptionPane.showConfirmDialog(this, fields, "Register", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO users (username, password) VALUES (?, ?)");
                ps.setString(1, username.getText());
                ps.setString(2, password.getText());
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "User Registered");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void loginUser() {
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        Object[] fields = {"Username:", username, "Password:", password};
        int option = JOptionPane.showConfirmDialog(this, fields, "Login", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String sql = "SELECT user_id FROM users WHERE username = ? AND password = ?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, username.getText());
                ps.setString(2, new String(password.getPassword()));
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    currentUserId = rs.getInt("user_id");
                    JOptionPane.showMessageDialog(this, "Login successful! Your User ID is: " + currentUserId);
                } else {
                    JOptionPane.showMessageDialog(this, "Invalid credentials.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void addItem() {
        if (currentUserId == -1) {
            JOptionPane.showMessageDialog(this, "Please login first.");
            return;
        }

        JTextField name = new JTextField();
        JTextField desc = new JTextField();
        JTextField price = new JTextField();
        Object[] fields = {"Item Name:", name, "Description:", desc, "Starting Price:", price};
        int option = JOptionPane.showConfirmDialog(this, fields, "Add Item", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                PreparedStatement ps = con.prepareStatement("INSERT INTO items (item_name, description, starting_price, user_id) VALUES (?, ?, ?, ?)");
                ps.setString(1, name.getText());
                ps.setString(2, desc.getText());
                ps.setDouble(3, Double.parseDouble(price.getText()));
                ps.setInt(4, currentUserId);
                ps.executeUpdate();
                JOptionPane.showMessageDialog(this, "Item Added");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void placeBid() {
        JTextField itemId = new JTextField();
        JTextField username = new JTextField();
        JTextField amount = new JTextField();
        Object[] fields = {"Item ID:", itemId, "Username:", username, "Bid Amount:", amount};
        int option = JOptionPane.showConfirmDialog(this, fields, "Place Bid", JOptionPane.OK_CANCEL_OPTION);
        if (option == JOptionPane.OK_OPTION) {
            try {
                String getUserIdSQL = "SELECT user_id FROM users WHERE username = ?";
                PreparedStatement psUser = con.prepareStatement(getUserIdSQL);
                psUser.setString(1, username.getText());
                ResultSet rs = psUser.executeQuery();
                if (rs.next()) {
                    int userId = rs.getInt("user_id");

                    PreparedStatement ps = con.prepareStatement("INSERT INTO bids (item_id, user_id, bid_amount) VALUES (?, ?, ?)");
                    ps.setInt(1, Integer.parseInt(itemId.getText()));
                    ps.setInt(2, userId);
                    ps.setDouble(3, Double.parseDouble(amount.getText()));
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Bid Placed");
                } else {
                    JOptionPane.showMessageDialog(this, "Username not found.");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    void viewHighestBid() {
        String itemId = JOptionPane.showInputDialog(this, "Enter Item ID:");
        try {
            PreparedStatement ps = con.prepareStatement("SELECT MAX(bid_amount) FROM bids WHERE item_id = ?");
            ps.setInt(1, Integer.parseInt(itemId));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Highest Bid: ₹" + rs.getDouble(1));
            } else {
                JOptionPane.showMessageDialog(this, "No bids found.");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        new AuctionSwingApp();
    }
}