package shoppingcart;

public class Product {
    private int id;
    private String name;
    private int categoryId;
    private String categoryName;
    private double price;
    private int stock;
    private String description;
    private String icon;
    private String imagePath;
    private double rating;

    public Product(int id, String name, int categoryId, String categoryName,
                    double price, int stock, String description, String icon,
                    String imagePath, double rating) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.price = price;
        this.stock = stock;
        this.description = description;
        this.icon = icon;
        this.imagePath = imagePath;
        this.rating = rating;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public int getStock() { return stock; }
    public String getDescription() { return description; }
    public String getIcon() { return icon; }
    public String getImagePath() { return imagePath; }
    public double getRating() { return rating; }

    public void setName(String name) { this.name = name; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }
    public void setPrice(double price) { this.price = price; }
    public void setStock(int stock) { this.stock = stock; }
    public void setDescription(String description) { this.description = description; }
    public void setIcon(String icon) { this.icon = icon; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setRating(double rating) { this.rating = rating; }

    public String getFormattedPrice() {
        return String.format("\u20B9%,.2f", price);
    }
}
