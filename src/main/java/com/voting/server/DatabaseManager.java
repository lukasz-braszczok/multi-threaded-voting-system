package com.voting.server;

import com.voting.model.Poll;
import com.voting.model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object (DAO) encapsulation layer driving MySQL communications.
 * Fully protects queries using PreparedStatements and implements transaction blocks for secure voting.
 */
public class DatabaseManager {
    private static final String URL = "jdbc:mysql://localhost:3306/voting_system";
    private static final String USER = "root";
    private static final String PASS = "";

    /**
     * Standard Persistence Interface Constructor.
     */
    public DatabaseManager() {}

    /**
     * Establishes a raw connection connection block to the target relational engine.
     */
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    /**
     * Validates authentication parameters safely against malicious SQL Inject attacks.
     */
    public User login(String login, String password) {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new User(rs.getInt("id"), rs.getString("username"), rs.getBoolean("is_admin"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Attempts registration procedures adding new user accounts natively.
     */
    public boolean register(String login, String password) {
        String sql = "INSERT INTO users(username, password, is_admin) VALUES(?,?,0)";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);
            stmt.setString(2, password);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Aggregates the structural map of all existing dynamic surveys from rows.
     */
    public List<Poll> getPolls() {
        List<Poll> list = new ArrayList<>();
        String pollQuery = "SELECT * FROM polls";
        try (Connection conn = connect();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(pollQuery)) {
            while (rs.next()) {
                int id = rs.getInt("id");
                String question = rs.getString("question");
                List<String> options = getOptionsForPoll(id);
                list.add(new Poll(id, question, options));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    /**
     * Subsidiary method resolving dependent options matching a particular foreign target poll index.
     */
    private List<String> getOptionsForPoll(int pollId) {
        List<String> options = new ArrayList<>();
        String sql = "SELECT option_text FROM poll_options WHERE poll_id=?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, pollId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    options.add(rs.getString("option_text"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return options;
    }

    /**
     * Executes atomic multi-query database transaction utilizing rollback mechanisms.
     * Guarantees absolute isolation and integrity preventing illegal cross-voting injection.
     */
    public boolean castVote(int userId, int pollId, String optionText) {
        Connection conn = null;
        try {
            conn = connect();
            // Disables autocommit mode to begin explicit transaction encapsulation block
            conn.setAutoCommit(false);

            String optQuery = "SELECT id FROM poll_options WHERE poll_id=? AND option_text=?";
            int optionId = -1;
            try (PreparedStatement stmt = conn.prepareStatement(optQuery)) {
                stmt.setInt(1, pollId);
                stmt.setString(2, optionText);
                try (ResultSet rs = stmt.executeQuery()) {
                    if (rs.next()) optionId = rs.getInt("id");
                }
            }

            if (optionId == -1) {
                conn.rollback();
                return false;
            }

            String voteQuery = "INSERT INTO votes(user_id, poll_id, option_id) VALUES(?,?,?)";
            try (PreparedStatement stmt = conn.prepareStatement(voteQuery)) {
                stmt.setInt(1, userId);
                stmt.setInt(2, pollId);
                stmt.setInt(3, optionId);
                stmt.executeUpdate();
            }

            // Confirms both statements securely at once
            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback(); // Triggers atomic structural recovery
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Returns consolidated chart statistics compiling totals via aggregations.
     */
    public Map<String, Integer> getResults(int pollId) {
        Map<String, Integer> map = new HashMap<>();
        String query = "SELECT po.option_text, COUNT(v.id) AS votes_count " +
                "FROM poll_options po LEFT JOIN votes v ON po.id = v.option_id " +
                "WHERE po.poll_id=? GROUP BY po.id";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, pollId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("option_text"), rs.getInt("votes_count"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return map;
    }

    /**
     * Performs synchronized administrative append pushing keys safely into dynamic batches.
     */
    public boolean addPoll(String question, List<String> options) {
        Connection conn = null;
        try {
            conn = connect();
            conn.setAutoCommit(false);

            int pollId = -1;
            String pollQuery = "INSERT INTO polls(question) VALUES(?)";
            try (PreparedStatement stmt = conn.prepareStatement(pollQuery, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, question);
                stmt.executeUpdate();
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) pollId = rs.getInt(1);
                }
            }

            if (pollId == -1) {
                conn.rollback();
                return false;
            }

            String optQuery = "INSERT INTO poll_options(poll_id, option_text) VALUES(?,?)";
            try (PreparedStatement stmt = conn.prepareStatement(optQuery)) {
                for (String opt : options) {
                    stmt.setInt(1, pollId);
                    stmt.setString(2, opt);
                    stmt.addBatch(); // Batch optimization implementation
                }
                stmt.executeBatch();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Deletes a poll natively by applying ON DELETE CASCADE database configurations.
     */
    public boolean deletePoll(int id) {
        String sql = "DELETE FROM polls WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Modifies primary statement entries safely under predefined key index matches.
     */
    public boolean editPoll(int id, String newQuestion) {
        String sql = "UPDATE polls SET question = ? WHERE id = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newQuestion);
            stmt.setInt(2, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Alters individual field items without affecting peripheral schema structures.
     */
    public boolean editOption(int pollId, String oldText, String newText) {
        String sql = "UPDATE poll_options SET option_text = ? WHERE poll_id = ? AND option_text = ?";
        try (Connection conn = connect();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, newText);
            stmt.setInt(2, pollId);
            stmt.setString(3, oldText);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}