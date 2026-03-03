import java.util.*;

public class BaiThucHanh {

    public static interface IRepository<T> {
        boolean add(T item);
        boolean removeById(String id);
        T findById(String id);
        List<T> findAll();
    }

    public static abstract class Product {
        protected String id;
        protected String name;
        protected double price;

        public Product(String id, String name, double price) {
            this.id = id;
            this.name = name;
            this.price = price;
        }

        public String getID() {
            return id;
        }
        public String getName() {
            return name;
        }
        public double getPrice() {
            return price;
        }
        public abstract double calculateFinalPrice();

        public void displayInfo() {
            System.out.printf("ID: %s | Name: %s | Price: %.0f | ", id, name, price);
        }
    }

    public static class ElectronicProduct extends Product {
        private int warrantyMonths;

        public ElectronicProduct(String id, String name, double price, int warrantyMonths) {
            super(id, name, price);
            this.warrantyMonths = warrantyMonths;
        }

        public int getWarrantyMonths() {
            return warrantyMonths;
        }

        @Override
        public double calculateFinalPrice() {
            if (warrantyMonths > 12) {
                return price + 1000000;
            }
            return price;
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.printf("Bao hanh: %d thang\n", warrantyMonths);
        }
    }

    public static class FoodProduct extends Product {
        private int discountPercent;

        public FoodProduct(String id, String name, double price, int discountPercent) {
            super(id, name, price);
            this.discountPercent = discountPercent;
        }

        public int getDiscountPercent() {
            return discountPercent;
        }

        @Override
        public double calculateFinalPrice() {
            return price - (price * discountPercent / 100.0);
        }

        @Override
        public void displayInfo() {
            super.displayInfo();
            System.out.printf(" Phan Tram giam gia: %d  | ", discountPercent);
        }
    }

    public static class ProductRepository implements IRepository<Product> {
        private List<Product> list;
        private Map<String, Product> mapById;

        public ProductRepository() {
            list = new ArrayList<>();
            mapById = new HashMap<>();
        }

        @Override
        public boolean add(Product item) {
            if (item == null || item.getID() == null) return false;
            if (mapById.containsKey(item.getID())) return false;
            list.add(item);
            mapById.put(item.getID(), item);
            return true;
        }

        @Override
        public boolean removeById(String id) {
            if (id == null) return false;
            Product p = mapById.remove(id);
            if (p == null) return false;
            return list.remove(p);
        }

        @Override
        public Product findById(String id) {
            if (id == null) return null;
            return mapById.get(id);
        }

        @Override
        public List<Product> findAll() {
            return new ArrayList<>(list);
        }

        public void sortByPriceAscending() {
            Collections.sort(list, Comparator.comparingDouble(Product::getPrice));
        }

        public Map<String, Integer> countByType() {
            Map<String, Integer> stats = new HashMap<>();
            for (Product p : list) {
                String typeName = p.getClass().getSimpleName();
                stats.put(typeName, stats.getOrDefault(typeName, 0) + 1);
            }
            return stats;
        }
    }

    public static void main(String[] args) {
        ProductRepository repo = new ProductRepository();

        repo.add(new ElectronicProduct("E001", "Laptop ", 15000000, 24));
        repo.add(new ElectronicProduct("E002", "Phone ", 8000000, 12));
        repo.add(new FoodProduct("E003", "Ban phim", 50000, 10));
        repo.add(new FoodProduct("E004", "Chuot", 20000, 0));

        System.out.println("Danh sach san pham");
        List<Product> all = repo.findAll();
        for (Product p : all) {
            p.displayInfo();
            System.out.printf("Thanh tien: %.0f /n", p.calculateFinalPrice());
        }

        System.out.println("\n Tim theo ID 'E001' ");
        Product found = repo.findById("E001");
        if (found != null) {
            found.displayInfo();
            System.out.printf("Thành tiền: %.0f /n", found.calculateFinalPrice());
        } else {
            System.out.println("Khong tim thay san pham");
        }

        repo.sortByPriceAscending();
        System.out.println("\n Danh sach sau khi sap xep theo gia tang dan");
        for (Product p : repo.findAll()) {
            System.out.printf("%s | Gia goc: %.0f | Thanh tien: %.0f /n",
                    p.getName(), p.getPrice(), p.calculateFinalPrice());
        }

        Map<String, Integer> stats = repo.countByType();
        System.out.println("\n Thong ke so luong theo loai");
        for (Map.Entry<String, Integer> e : stats.entrySet()) {
            System.out.printf("%s: %d%n", e.getKey(), e.getValue());
        }
    }
}