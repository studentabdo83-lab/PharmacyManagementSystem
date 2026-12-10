package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Sale {
    private String id;
    private LocalDateTime timestamp;
    private String cashier;
    private String customerName;
    private List<SaleItem> items;

    public Sale() {
        this.items = new ArrayList<>();
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getCashier() {
        return cashier;
    }

    public void setCashier(String cashier) {
        this.cashier = cashier;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    public void addItem(SaleItem item) {
        items.add(item);
    }

    public double getTotal() {
        double total = 0;
        for (SaleItem item : items) {
            total += item.getLineTotal();
        }
        return total;
    }

    public int getItemCount() {
        int count = 0;
        for (SaleItem item : items) {
            count += item.getQuantity();
        }
        return count;
    }
}
