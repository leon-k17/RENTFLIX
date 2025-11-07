public class Property {
    private int id;
    private String title;
    private String address;
    private String city;
    private double price;
    private int bedrooms;
    private int bathrooms;
    private String description;
    private String imageUrl;
    private String propertyType;
    private String status;
    private boolean verified;
    private String landlordName;
    
    // ⭐ NEW FIELD
    private boolean favorite;

    public Property() {
        // no-arg constructor
    }

    public Property(int id, String title, String address, double price, int bedrooms, int bathrooms, String description) {
        this.id = id;
        this.title = title;
        this.address = address;
        this.price = price;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
        this.description = description;
    }

    // ID
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Title
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    // Address
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    // City
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    // Price
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    // Bedrooms
    public int getBedrooms() { return bedrooms; }
    public void setBedrooms(int bedrooms) { this.bedrooms = bedrooms; }

    // Bathrooms
    public int getBathrooms() { return bathrooms; }
    public void setBathrooms(int bathrooms) { this.bathrooms = bathrooms; }

    // Description
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    // Image URL
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    // Property type
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }

    // Status
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // Verified
    public boolean isVerified() { return verified; }
    public void setVerified(boolean verified) { this.verified = verified; }

    // ⭐ NEW METHODS for favorites
    public boolean isFavorite() { 
        return favorite; 
    }
    public void setFavorite(boolean favorite) { 
        this.favorite = favorite; 
    }

    public String getLandlordName() {
    return landlordName;
}

public void setLandlordName(String landlordName) {
    this.landlordName = landlordName;
}
}
