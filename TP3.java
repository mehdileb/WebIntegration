import java.io.Serializable;
import java.rmi.Naming;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.server.UnicastRemoteObject;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TP3RMI_VSCode {

    // Exercice 1
    public interface FibonacciService extends Remote {
        long fibonacci(int n) throws RemoteException;
    }

    public static class FibonacciServiceImpl extends UnicastRemoteObject implements FibonacciService {
        protected FibonacciServiceImpl() throws RemoteException {
            super();
        }

        public long fibonacci(int n) throws RemoteException {
            if (n < 0) throw new RemoteException("n doit etre >= 0");
            if (n == 0) return 0;
            if (n == 1) return 1;

            long a = 0;
            long b = 1;
            long c = 0;

            for (int i = 2; i <= n; i++) {
                c = a + b;
                a = b;
                b = c;
            }
            return b;
        }
    }

    // Exercice 2
    public static class Compte implements Serializable {
        private int id;
        private String nom;
        private double solde;

        public Compte(int id, String nom, double solde) {
            this.id = id;
            this.nom = nom;
            this.solde = solde;
        }

        public int getId() {
            return id;
        }

        public String getNom() {
            return nom;
        }

        public double getSolde() {
            return solde;
        }

        public void setSolde(double solde) {
            this.solde = solde;
        }

        public String toString() {
            return "Compte{id=" + id + ", nom='" + nom + "', solde=" + solde + "}";
        }
    }

    public interface BankService extends Remote {
        double consulterSolde(int id) throws RemoteException;
        void retirer(int id, double montant) throws RemoteException;
        void transferer(int idSource, int idDestination, double montant) throws RemoteException;
        String retournerNomClient(int id) throws RemoteException;
        Compte recupererCompte(int id) throws RemoteException;
    }

    public static class BankServiceImpl extends UnicastRemoteObject implements BankService {
        private Map<Integer, Compte> comptes;

        protected BankServiceImpl() throws RemoteException {
            super();
            comptes = new HashMap<>();
        }

        public void ajouterCompte(Compte compte) {
            comptes.put(compte.getId(), compte);
        }

        public double consulterSolde(int id) throws RemoteException {
            Compte c = comptes.get(id);
            if (c == null) throw new RemoteException("Compte introuvable");
            return c.getSolde();
        }

        public void retirer(int id, double montant) throws RemoteException {
            Compte c = comptes.get(id);
            if (c == null) throw new RemoteException("Compte introuvable");
            if (montant <= 0) throw new RemoteException("Montant invalide");
            if (c.getSolde() < montant) throw new RemoteException("Solde insuffisant");
            c.setSolde(c.getSolde() - montant);
        }

        public void transferer(int idSource, int idDestination, double montant) throws RemoteException {
            Compte source = comptes.get(idSource);
            Compte dest = comptes.get(idDestination);
            if (source == null || dest == null) throw new RemoteException("Compte source ou destination introuvable");
            if (montant <= 0) throw new RemoteException("Montant invalide");
            if (source.getSolde() < montant) throw new RemoteException("Solde insuffisant");

            source.setSolde(source.getSolde() - montant);
            dest.setSolde(dest.getSolde() + montant);
        }

        public String retournerNomClient(int id) throws RemoteException {
            Compte c = comptes.get(id);
            if (c == null) throw new RemoteException("Compte introuvable");
            return c.getNom();
        }

        public Compte recupererCompte(int id) throws RemoteException {
            Compte c = comptes.get(id);
            if (c == null) throw new RemoteException("Compte introuvable");
            return c;
        }
    }

    // Exercice 3
    public static class Sale implements Serializable {
        private int saleId;
        private String product;
        private String region;
        private double amount;
        private LocalDate date;

        public Sale(int saleId, String product, String region, double amount, LocalDate date) {
            this.saleId = saleId;
            this.product = product;
            this.region = region;
            this.amount = amount;
            this.date = date;
        }

        public int getSaleId() {
            return saleId;
        }

        public String getProduct() {
            return product;
        }

        public String getRegion() {
            return region;
        }

        public double getAmount() {
            return amount;
        }

        public LocalDate getDate() {
            return date;
        }

        public String toString() {
            return "Sale{saleId=" + saleId + ", product='" + product + "', region='" + region + "', amount=" + amount + ", date=" + date + "}";
        }
    }

    public interface SalesService extends Remote {
        void addSale(Sale sale) throws RemoteException;
        double getTotalRevenue() throws RemoteException;
        double getRevenueByRegion(String region) throws RemoteException;
        String getMostSoldProduct() throws RemoteException;
        List<Sale> getSalesAbove(double montant) throws RemoteException;
        List<Sale> getAllSales() throws RemoteException;
    }

    public static class SalesServiceImpl extends UnicastRemoteObject implements SalesService {
        private List<Sale> sales;

        protected SalesServiceImpl() throws RemoteException {
            super();
            sales = new ArrayList<>();
        }

        public void addSale(Sale sale) throws RemoteException {
            sales.add(sale);
        }

        public double getTotalRevenue() throws RemoteException {
            double total = 0;
            for (Sale s : sales) total += s.getAmount();
            return total;
        }

        public double getRevenueByRegion(String region) throws RemoteException {
            double total = 0;
            for (Sale s : sales) {
                if (s.getRegion().equalsIgnoreCase(region)) total += s.getAmount();
            }
            return total;
        }

        public String getMostSoldProduct() throws RemoteException {
            if (sales.isEmpty()) return "Aucune vente";

            Map<String, Integer> compteur = new HashMap<>();
            for (Sale s : sales) {
                compteur.put(s.getProduct(), compteur.getOrDefault(s.getProduct(), 0) + 1);
            }

            String bestProduct = null;
            int max = 0;
            for (Map.Entry<String, Integer> e : compteur.entrySet()) {
                if (e.getValue() > max) {
                    max = e.getValue();
                    bestProduct = e.getKey();
                }
            }
            return bestProduct;
        }

        public List<Sale> getSalesAbove(double montant) throws RemoteException {
            List<Sale> result = new ArrayList<>();
            for (Sale s : sales) {
                if (s.getAmount() > montant) result.add(s);
            }
            return result;
        }

        public List<Sale> getAllSales() throws RemoteException {
            return new ArrayList<>(sales);
        }
    }

    public static void main(String[] args) {
        try {
            try {
                LocateRegistry.createRegistry(1099);
            } catch (Exception e) {
                System.out.println("Registry deja lance");
            }

            FibonacciService fibService = new FibonacciServiceImpl();
            Naming.rebind("rmi://localhost/FibonacciService", fibService);

            BankServiceImpl bankService = new BankServiceImpl();
            bankService.ajouterCompte(new Compte(1, "Ali", 5000));
            bankService.ajouterCompte(new Compte(2, "Sara", 3200));
            bankService.ajouterCompte(new Compte(3, "Youssef", 7100));
            Naming.rebind("rmi://localhost/BankService", bankService);

            SalesService salesService = new SalesServiceImpl();
            salesService.addSale(new Sale(1, "Laptop", "Nord", 12000, LocalDate.of(2026, 3, 1)));
            salesService.addSale(new Sale(2, "Mouse", "Sud", 300, LocalDate.of(2026, 3, 2)));
            salesService.addSale(new Sale(3, "Laptop", "Nord", 13000, LocalDate.of(2026, 3, 3)));
            salesService.addSale(new Sale(4, "Keyboard", "Est", 800, LocalDate.of(2026, 3, 4)));
            salesService.addSale(new Sale(5, "Screen", "Nord", 2500, LocalDate.of(2026, 3, 5)));
            Naming.rebind("rmi://localhost/SalesService", salesService);

            System.out.println("=== Exercice 1 ===");
            FibonacciService fibClient = (FibonacciService) Naming.lookup("rmi://localhost/FibonacciService");
            System.out.println("Fibonacci(8) = " + fibClient.fibonacci(8));

            System.out.println("\n=== Exercice 2 ===");
            BankService bankClient = (BankService) Naming.lookup("rmi://localhost/BankService");
            System.out.println("Nom client 1 : " + bankClient.retournerNomClient(1));
            System.out.println("Solde client 1 avant retrait : " + bankClient.consulterSolde(1));
            bankClient.retirer(1, 500);
            System.out.println("Solde client 1 apres retrait : " + bankClient.consulterSolde(1));
            bankClient.transferer(3, 2, 1000);
            System.out.println("Compte 2 : " + bankClient.recupererCompte(2));
            System.out.println("Compte 3 : " + bankClient.recupererCompte(3));

            System.out.println("\n=== Exercice 3 ===");
            SalesService salesClient = (SalesService) Naming.lookup("rmi://localhost/SalesService");
            System.out.println("Chiffre d'affaires total : " + salesClient.getTotalRevenue());
            System.out.println("CA region Nord : " + salesClient.getRevenueByRegion("Nord"));
            System.out.println("Produit le plus vendu : " + salesClient.getMostSoldProduct());
            System.out.println("Ventes > 1000 : " + salesClient.getSalesAbove(1000));
            System.out.println("Toutes les ventes : " + salesClient.getAllSales());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
