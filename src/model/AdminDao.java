package model;

import cafe2.ForgotPassword;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.function.Function;
import java.util.function.Consumer;

public class AdminDao {

    // Connection is still shared as per original design, but we'll try to use it locally where possible or just use the reference.
    private final Connection con = CConnection.getConnection();
    
    // Functional Interfaces for SQL operations
    @FunctionalInterface
    private interface SQLFunction<T, R> {
        R apply(T t) throws SQLException;
    }

    @FunctionalInterface
    private interface SQLConsumer<T> {
        void accept(T t) throws SQLException;
    }

    public AdminDao() {
        // Init auto-commit using functional consumer
        safeExecute(c -> {
            if (c != null && c.getAutoCommit()) {
                c.setAutoCommit(false);
            }
        });
    }

    public int getMaxRowAdminTable() {
        return query("select max(id) from admin", 
            rs -> {
                int row = 0;
                if (rs.next()) {
                    row = rs.getInt(1);
                }
                return row + 1;
            }, 
            1 // Default value if error
        );
    }

    public boolean isAdminNameExist(String username) {
        return query("select * from admin where username = ?", 
            ps -> ps.setString(1, username),
            rs -> rs.next(),
            false
        );
    }

    public boolean insert(Admin admin) {
        String sql = "insert into admin (id,username,password,s_ques,ans) values(?,?,?,?,?)";
        return updateTransaction(sql, ps -> {
            ps.setInt(1, admin.getId());
            ps.setString(2, admin.getUsername());
            ps.setString(3, admin.getPassword());
            ps.setString(4, admin.getsQues());
            ps.setString(5, admin.getAns());
        });
    }

    public boolean login(String username, String password) {
        return query("select * from admin where username = ? and password = ?", 
            ps -> {
                ps.setString(1, username);
                ps.setString(2, password);
            },
            rs -> rs.next(),
            false
        );
    }

    public boolean getSecurity(String username) {
        return query("select * from admin where username = ?", 
            ps -> ps.setString(1, username),
            rs -> {
                if (rs.next()) {
                    ForgotPassword.jTextField4.setText(rs.getString(4));
                    return true;
                }
                return false;
            },
            false
        );
    }

    public boolean getAns(String username, String newAns) {
        return query("select * from admin where username = ?", 
            ps -> ps.setString(1, username),
            rs -> {
                if (rs.next()) {
                    String oldAns = rs.getString(5);
                    return newAns.equals(oldAns);
                }
                return false;
            },
            false
        );
    }

    public boolean setPassword(String username, String password) {
        String sql = "update admin set password = ? where username = ?";
        return updateTransaction(sql, ps -> {
            ps.setString(1, password);
            ps.setString(2, username);
        });
    }

    public void beginTransaction() {
        safeExecute(c -> c.setAutoCommit(false));
    }

    public void commitTransaction() {
        safeExecute(Connection::commit);
    }

    public void rollbackTransaction() {
        safeExecute(Connection::rollback);
    }

    // ================= HELPER METHODS =================

    private void safeExecute(SQLConsumer<Connection> action) {
        try {
            action.accept(con);
        } catch (SQLException ex) {
            Logger.getLogger(AdminDao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // Query with Statement (no params)
    private <R> R query(String sql, SQLFunction<ResultSet, R> mapper, R defaultValue) {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapper.apply(rs);
        } catch (SQLException ex) {
            Logger.getLogger(AdminDao.class.getName()).log(Level.SEVERE, null, ex);
            return defaultValue;
        }
    }

    // Query with PreparedStatement
    private <R> R query(String sql, SQLConsumer<PreparedStatement> paramSetter, SQLFunction<ResultSet, R> mapper, R defaultValue) {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            paramSetter.accept(ps);
            try (ResultSet rs = ps.executeQuery()) {
                return mapper.apply(rs);
            }
        } catch (Exception ex) {
            Logger.getLogger(AdminDao.class.getName()).log(Level.SEVERE, null, ex);
            return defaultValue;
        }
    }

    // Update with Transaction handling
    private boolean updateTransaction(String sql, SQLConsumer<PreparedStatement> paramSetter) {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            paramSetter.accept(ps);
            boolean result = ps.executeUpdate() > 0;
            con.commit(); 
            return result;
        } catch (Exception e) {
            try {
                con.rollback();
            } catch (SQLException rollbackEx) {
                Logger.getLogger(AdminDao.class.getName()).log(Level.SEVERE, "Rollback failed", rollbackEx);
            }
            Logger.getLogger(AdminDao.class.getName()).log(Level.SEVERE, null, e);
            return false;
        }
    }
}
