import java.io.*;
import java.util.Random;

public class DatasetGenerator {
    private static final Random rand = new Random();
    private static final String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    
    // Generate random string of length between min and max
    private static String generateRandomString(int min, int max) {
        int length = rand.nextInt(max - min + 1) + min;
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(CHARS.charAt(rand.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
    
    // Generate random gender
    private static String generateGender() {
        return rand.nextBoolean() ? "male" : "female";
    }
    
    // Generate Buyers dataset
    private static void generateBuyers(String filename, int numBuyers) throws IOException {
        System.out.println("Generating Buyers dataset...");
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        
        for (int i = 1; i <= numBuyers; i++) {
            int buyerID = i;
            String buyerName = generateRandomString(10, 15);
            int buyerAge = rand.nextInt(64) + 12; // 12 to 75
            String buyerGender = generateGender();
            float buyerSalary = 3500 + rand.nextFloat() * (11000 - 3500);
            
            writer.write(buyerID + "," + buyerName + "," + buyerAge + "," + 
                        buyerGender + "," + String.format("%.2f", buyerSalary));
            writer.newLine();
            
            if (i % 1000 == 0) {
                System.out.println("Generated " + i + " buyers...");
            }
        }
        
        writer.close();
        System.out.println("Buyers dataset created successfully!");
    }
    
    // Generate Purchases dataset
    private static void generatePurchases(String filename, int numPurchases, int numBuyers) throws IOException {
        System.out.println("Generating Purchases dataset...");
        BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
        
        for (int i = 1; i <= numPurchases; i++) {
            int purchID = i;
            int buyerID = rand.nextInt(numBuyers) + 1; // 1 to 10,000
            float purchPrice = 10 + rand.nextFloat() * (100 - 10);
            int purchNumItems = rand.nextInt(10) + 1; // 1 to 10
            
            writer.write(purchID + "," + buyerID + "," + 
                        String.format("%.2f", purchPrice) + "," + purchNumItems);
            writer.newLine();
            
            if (i % 50000 == 0) {
                System.out.println("Generated " + i + " purchases...");
            }
        }
        
        writer.close();
        System.out.println("Purchases dataset created successfully!");
    }
    
    public static void main(String[] args) {
        try {
            // Generate 10,000 buyers
            generateBuyers("Buyers.txt", 10000);
            
            // Generate 1,000,000 purchases
            generatePurchases("Purchases.txt", 1000000, 10000);
            
            System.out.println("\nDataset generation completed!");
            System.out.println("Files created: Buyers.txt and Purchases.txt");
            
        } catch (IOException e) {
            System.err.println("Error generating datasets: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
