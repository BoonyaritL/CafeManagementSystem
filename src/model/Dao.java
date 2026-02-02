package model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.util.function.Consumer;
import java.util.function.Function;

public class Dao {

    private final Connection con = CConnection.getConnection();
    
    // Functional Interfaces
    @FunctionalInterface
    private interface SQLFunction<T, R> {
        R apply(T t) throws SQLException;
    }

    @FunctionalInterface
    private interface SQLConsumer<T> {
        void accept(T t) throws SQLException;
    }

    public Dao() {
        safeExecute(c -> {
            if (c != null && c.getAutoCommit()) {
                c.setAutoCommit(false);
            }
        });
    }

    public boolean insertProduct(Product p) {
        String sql = "insert into product (name,price,image) values(?,?,?)";
        return updateTransaction(sql, ps -> {
            ps.setString(1, p.getName());
            ps.setDouble(2, p.getPrice());
            ps.setBytes(3, p.getImage());
        });
    }

    public void getallProducts(JTable table) {
        query("SELECT * FROM product ORDER BY id DESC", rs -> {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            while (rs.next()) {
                Object[] row = new Object[4];
                row[0] = rs.getInt(1);
                row[1] = rs.getString(2);
                row[2] = rs.getDouble(3);
                row[3] = rs.getBytes(4);
                model.addRow(row);
            }
            return null;
        }, null);
    }

    public boolean update(Product product) {
        String sql = "update product set name = ?,price = ? where id =?";
        return updateTransaction(sql, ps -> {
            ps.setString(1, product.getName());
            ps.setDouble(2, product.getPrice());
            ps.setInt(3, product.getId());
        });
    }

    public boolean delete(Product product) {
        return updateTransaction("delete from product where id = ?", 
            ps -> ps.setInt(1, product.getId())
        );
    }

    public int getMaxRowOrderTable() {
        return query("select max(cid) from cart", rs -> {
            int row = 0;
            while (rs.next()) {
                row = rs.getInt(1);
            }
            return row + 1;
        }, 1);
    }

    public boolean isProductExist(int cid, int pid) {
        return query("select * from cart where cid = ? and pid = ?", 
            ps -> {
                ps.setInt(1, cid);
                ps.setInt(2, pid);
            },
            rs -> rs.next(),
            false
        );
    }

    public boolean insertCart(Cart cart) {
        String sql = "insert into cart (cid,pid,pName,qty,price,total) values(?,?,?,?,?,?)";
        return updateTransaction(sql, ps -> {
            ps.setInt(1, cart.getId());
            ps.setInt(2, cart.getPid());
            ps.setString(3, cart.getpName());
            ps.setInt(4, cart.getQty());
            ps.setDouble(5, cart.getPrice());
            ps.setDouble(6, cart.getTotal());
        });
    }

    public int getMaxRowPaymentTable() {
        return query("select max(pid) from payment", rs -> {
            int row = 0;
            while (rs.next()) {
                row = rs.getInt(1);
            }
            return row + 1;
        }, 1);
    }

    public int getMaxRowCartTable() {
        return query("select max(cid) from cart", rs -> {
            int row = 0;
            while (rs.next()) {
                row = rs.getInt(1);
            }
            return row; // Note: original code returned row (not row + 1) for this method
        }, 0);
    }

    public double subTotal() {
        int cid = getMaxRowCartTable();
        // Fixed: Use PreparedStatement to avoid concatenation
        return query("select sum(total) as 'total' from cart where cid = ?", 
            ps -> ps.setInt(1, cid),
            rs -> {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return 0.0;
            },
            0.0
        );
    }

    public void getProductsFromCart(JTable table) {
        int cid = getMaxRowCartTable();
        query("SELECT * FROM cart where cid =?", 
            ps -> ps.setInt(1, cid),
            rs -> {
                DefaultTableModel model = (DefaultTableModel) table.getModel();
                while (rs.next()) {
                    Object[] row = new Object[6];
                    row[0] = rs.getInt(1);
                    row[1] = rs.getInt(2);
                    row[2] = rs.getString(3);
                    row[3] = rs.getInt(4);
                    row[4] = rs.getDouble(5);
                    row[5] = rs.getDouble(6);
                    model.addRow(row);
                }
                return null;
            }, 
            null
        );
    }

    public boolean insertPayment(Payment payment) {
        String sql = "insert into payment (pid, cName, proid, pName, total, pdate) values(?,?,?,?,?,?)";
        return updateTransaction(sql, ps -> {
            ps.setInt(1, payment.getPid());
            ps.setString(2, payment.getcName());
            ps.setString(3, payment.getProId());
            ps.setString(4, payment.getProName());
            ps.setDouble(5, payment.getTotal());
            LocalDate date = LocalDate.parse(payment.getDate(), DateTimeFormatter.ofPattern("yyyy-MM-dd"));
            ps.setDate(6, java.sql.Date.valueOf(date));
        });
    }

    public boolean deleteCart(int cid) {
        return updateTransaction("delete from cart where cid = ?", ps -> ps.setInt(1, cid));
    }

    public void getPaymentDetails(JTable table) {
        query("SELECT * FROM payment order by pid desc", rs -> {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            while (rs.next()) {
                Object[] row = new Object[6];
                row[0] = rs.getInt(1);
                row[1] = rs.getString(2);
                row[2] = rs.getString(3);
                row[3] = rs.getString(4);
                row[4] = rs.getDouble(5);
                row[5] = rs.getString(6);
                model.addRow(row);
            }
            return null;
        }, null);
    }

    public int totalProducts() {
        return query("select count(*) as 'total' from product", rs -> {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }, 0);
    }

    public double todayRevenue(String date) {
        return query("select sum(total) as 'total' from payment where pdate = ?", 
            ps -> ps.setString(1, date),
            rs -> {
                if (rs.next()) {
                    return rs.getDouble(1);
                }
                return 0.0;
            }, 
            0.0
        );
    }

    public double totalRevenue() {
        return query("select sum(total) as 'total' from payment ", rs -> {
            if (rs.next()) {
                return rs.getDouble(1);
            }
            return 0.0;
        }, 0.0);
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
            Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    // Query with Statement (no params)
    private <R> R query(String sql, SQLFunction<ResultSet, R> mapper, R defaultValue) {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            return mapper.apply(rs);
        } catch (SQLException ex) {
            Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, null, ex);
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
            Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, null, ex);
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
                Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, "Rollback failed", rollbackEx);
            }
            // Simplified error logging to avoid duplication in catch block
            if (!(e instanceof SQLException)) {
                 Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, null, e);
            } else {
                 Logger.getLogger(Dao.class.getName()).log(Level.SEVERE, null, e);
            }
            return false;
        }
    }
}
