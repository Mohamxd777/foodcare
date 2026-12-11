package foodcare.service;

import java.util.*;

public final class TabularReport {
  public final String title;
  public final List<String> columns;
  public final List<List<String>> rows;

  public TabularReport(String title, List<String> columns, List<List<String>> rows) {
    this.title = title;
    this.columns = Collections.unmodifiableList(new ArrayList<>(columns));
    List<List<String>> copy = new ArrayList<>();
    for (List<String> row : rows) copy.add(Collections.unmodifiableList(new ArrayList<>(row)));
    this.rows = Collections.unmodifiableList(copy);
  }
}
