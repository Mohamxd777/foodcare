package foodcare.service;

import foodcare.domain.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;

public final class ReportService {
  private ReportService() {}

  public static TabularReport build(
      BankState s, String type, LocalDate from, LocalDate to, LocalDate today) {
    if (from.isAfter(to))
      throw new IllegalArgumentException("Start date must be on or before end date.");
    List<List<String>> rows = new ArrayList<>();
    if (type.equals("Inventory")) {
      for (FoodProduct p : s.products)
        rows.add(
            Arrays.asList(
                p.getName(),
                p.getCategory().toString(),
                Validation.number(Stock.available(s, p.getId(), today)),
                p.getUnit().toString(),
                Validation.number(p.getReorderLevel())));
      return new TabularReport(
          "Inventory as of " + today,
          Arrays.asList("Product", "Category", "Available", "Unit", "Low-stock threshold"),
          rows);
    }
    if (type.equals("Donations")) {
      for (InventoryBatch b : s.batches)
        if (!b.getReceivedDate().isBefore(from) && !b.getReceivedDate().isAfter(to)) {
          FoodProduct p = s.product(b.getProductId());
          rows.add(
              Arrays.asList(
                  b.getReceivedDate().toString(),
                  s.donor(b.getDonorId()).getName(),
                  p.getName(),
                  Validation.number(b.getReceived()),
                  p.getUnit().toString(),
                  b.getExpiry().toString()));
        }
      return new TabularReport(
          "Donations received: " + from + " to " + to,
          Arrays.asList("Received", "Donor", "Product", "Quantity", "Unit", "Expiry"),
          rows);
    }
    if (type.equals("Write-offs")) {
      for (WriteOff w : s.writeOffs)
        if (!w.getDate().isBefore(from) && !w.getDate().isAfter(to)) {
          InventoryBatch b = s.batch(w.getBatchId());
          FoodProduct p = s.product(b.getProductId());
          rows.add(
              Arrays.asList(
                  w.getDate().toString(),
                  p.getName(),
                  w.getBatchId(),
                  Validation.number(w.getQuantity()),
                  p.getUnit().toString(),
                  w.getReason()));
        }
      return new TabularReport(
          "Stock write-offs: " + from + " to " + to,
          Arrays.asList("Date", "Product", "Batch", "Quantity", "Unit", "Reason"),
          rows);
    }
    if (type.equals("Distributions")) {
      for (Distribution d : s.distributions) {
        LocalDate date = d.getDelivered() == null ? d.getCreated() : d.getDelivered();
        if (!date.isBefore(from) && !date.isAfter(to))
          rows.add(
              Arrays.asList(
                  d.getId(),
                  s.beneficiary(d.getBeneficiaryId()).getName(),
                  d.getCreated().toString(),
                  d.getScheduled().toString(),
                  d.getDelivered() == null ? "" : d.getDelivered().toString(),
                  d.getStatus().toString(),
                  String.valueOf(d.getItems().size())));
      }
      return new TabularReport(
          "Distributions (delivery date, or creation if not delivered)",
          Arrays.asList(
              "ID", "Beneficiary", "Created", "Planned", "Delivered", "Status", "Product types"),
          rows);
    }
    throw new IllegalArgumentException("Unknown report type.");
  }

  private static String cell(String value) {
    if (!value.isEmpty() && "=+-@\t\r".indexOf(value.charAt(0)) >= 0) value = "'" + value;
    return "\"" + value.replace("\"", "\"\"") + "\"";
  }

  public static void exportCsv(TabularReport report, Path destination) throws IOException {
    try (BufferedWriter out = Files.newBufferedWriter(destination, StandardCharsets.UTF_8)) {
      List<List<String>> all = new ArrayList<>();
      all.add(report.columns);
      all.addAll(report.rows);
      for (List<String> row : all) {
        for (int i = 0; i < row.size(); i++) {
          if (i > 0) out.write(',');
          out.write(cell(row.get(i)));
        }
        out.newLine();
      }
    }
  }
}
