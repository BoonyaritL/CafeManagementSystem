package test;

import model.AdminDao;
import model.Dao;
import model.Product;

public class RefactorTest {
    public static void main(String[] args) {
        System.out.println("Starting Refactor Verification...");

        // Test AdminDao //
        System.out.println("\nTesting AdminDao:");
        AdminDao adminDao = new AdminDao();
        try {
            int maxRow = adminDao.getMaxRowAdminTable();
            System.out.println("Max Row Admin: " + maxRow);
            
            boolean exists = adminDao.isAdminNameExist("admin"); // Assuming 'admin' might exist
            System.out.println("Is 'admin' exist: " + exists);
        } catch (Exception e) {
            System.err.println("AdminDao Test Failed: " + e.getMessage());
            e.printStackTrace();
        }

        // Test Dao //
        System.out.println("\nTesting Dao:");
        Dao dao = new Dao();
        try {
            int totalProducts = dao.totalProducts();
            System.out.println("Total Products: " + totalProducts);
            
            double totalRev = dao.totalRevenue();
            System.out.println("Total Revenue: " + totalRev);
            
        } catch (Exception e) {
            System.err.println("Dao Test Failed: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("\nVerification Complete.");
    }
}
