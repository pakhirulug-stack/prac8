package Prac8;

interface IReport {
    String generate();
}

class SalesReport implements IReport {
    public String generate() {
        return "Sales Report: Order1 - $120, Order2 - $250";
    }
}

class UserReport implements IReport {
    public String generate() {
        return "User Report: UserA, UserB, UserC";
    }
}

abstract class ReportDecorator implements IReport {
    protected IReport report;

    public ReportDecorator(IReport report) {
        this.report = report;
    }
}

class DateFilterDecorator extends ReportDecorator {
    public DateFilterDecorator(IReport report) {
        super(report);
    }

    public String generate() {
        return report.generate() + "\nFiltered by date (2026)";
    }
}

class SortingDecorator extends ReportDecorator {
    public SortingDecorator(IReport report) {
        super(report);
    }

    public String generate() {
        return report.generate() + "\nSorted by date";
    }
}

class CsvExportDecorator extends ReportDecorator {
    public CsvExportDecorator(IReport report) {
        super(report);
    }

    public String generate() {
        return report.generate() + "\nExported to CSV format";
    }
}

class PdfExportDecorator extends ReportDecorator {
    public PdfExportDecorator(IReport report) {
        super(report);
    }

    public String generate() {
        return report.generate() + "\nExported to PDF format";
    }
}


interface IInternalDeliveryService {
    void deliverOrder(String orderId);
    String getDeliveryStatus(String orderId);
}

class InternalDeliveryService implements IInternalDeliveryService {

    public void deliverOrder(String orderId) {
        System.out.println("Internal delivery started for order: " + orderId);
    }

    public String getDeliveryStatus(String orderId) {
        return "Internal delivery status: In transit for " + orderId;
    }
}


class ExternalLogisticsServiceA {

    public void shipItem(int itemId) {
        System.out.println("External Service A shipping item: " + itemId);
    }

    public String trackShipment(int shipmentId) {
        return "Tracking shipment A: " + shipmentId;
    }
}

class ExternalLogisticsServiceB {

    public void sendPackage(String packageInfo) {
        System.out.println("External Service B sending package: " + packageInfo);
    }

    public String checkPackageStatus(String trackingCode) {
        return "Package B status for: " + trackingCode;
    }
}


class LogisticsAdapterA implements IInternalDeliveryService {

    private ExternalLogisticsServiceA serviceA;

    public LogisticsAdapterA(ExternalLogisticsServiceA serviceA) {
        this.serviceA = serviceA;
    }

    public void deliverOrder(String orderId) {
        int id = Integer.parseInt(orderId);
        serviceA.shipItem(id);
    }

    public String getDeliveryStatus(String orderId) {
        int id = Integer.parseInt(orderId);
        return serviceA.trackShipment(id);
    }
}

class LogisticsAdapterB implements IInternalDeliveryService {

    private ExternalLogisticsServiceB serviceB;

    public LogisticsAdapterB(ExternalLogisticsServiceB serviceB) {
        this.serviceB = serviceB;
    }

    public void deliverOrder(String orderId) {
        serviceB.sendPackage("Order " + orderId);
    }

    public String getDeliveryStatus(String orderId) {
        return serviceB.checkPackageStatus("TR-" + orderId);
    }
}


class DeliveryServiceFactory {

    public static IInternalDeliveryService getService(String type) {

        if (type.equalsIgnoreCase("internal")) {
            return new InternalDeliveryService();
        }

        if (type.equalsIgnoreCase("A")) {
            return new LogisticsAdapterA(new ExternalLogisticsServiceA());
        }

        if (type.equalsIgnoreCase("B")) {
            return new LogisticsAdapterB(new ExternalLogisticsServiceB());
        }

        return null;
    }
}


public class Main {

    public static void main(String[] args) {

        IReport report = new SalesReport();
        report = new DateFilterDecorator(report);
        report = new SortingDecorator(report);
        report = new CsvExportDecorator(report);

        System.out.println("REPORT RESULT:");
        System.out.println(report.generate());


        IInternalDeliveryService delivery =
                DeliveryServiceFactory.getService("A");

        delivery.deliverOrder("101");

        System.out.println(
                delivery.getDeliveryStatus("101")
        );


        IInternalDeliveryService delivery2 =
                DeliveryServiceFactory.getService("internal");

        delivery2.deliverOrder("202");

        System.out.println(
                delivery2.getDeliveryStatus("202")
        );
    }
}