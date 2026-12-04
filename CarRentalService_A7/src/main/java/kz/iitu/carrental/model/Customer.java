
package kz.iitu.carrental.model;

public class Customer implements Identifiable {
    private final String id;
    private final String name;
    private final String phone;

    public Customer(String id, String name, String phone) {
        if (id == null || id.isBlank() || name == null || name.isBlank() ||
                phone == null || phone.isBlank()) {
            throw new IllegalArgumentException("Клиент ID нөмірін, аты-жөнін және телефон нөмірін енгізу қажет.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.phone = phone.trim();
    }
    @Override public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    @Override public String toString() { return id + " | " + name + " | " + phone; }
}
