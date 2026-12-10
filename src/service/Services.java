package service;

public final class Services {

    public static final UserService USERS = new UserService();
    public static final MedicineService MEDICINES = new MedicineService();
    public static final SupplierService SUPPLIERS = new SupplierService();
    public static final SalesService SALES = new SalesService();
    public static final InventoryService INVENTORY = new InventoryService();
    public static final ReportService REPORTS = new ReportService();

    private Services() {
    }
}
