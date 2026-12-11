package foodcare;

import foodcare.repository.*;
import foodcare.service.*;
import foodcare.ui.*;
import java.nio.file.*;
import java.time.Clock;
import javax.swing.*;

public final class Application {
  private Application() {}

  public static void main(String[] args) {
    UI.install();
    boolean demo = false;
    Path custom = null;
    for (int i = 0; i < args.length; i++) {
      if (args[i].equals("--demo")) demo = true;
      else if (args[i].equals("--db") && i + 1 < args.length) custom = Paths.get(args[++i]);
      else throw new IllegalArgumentException("Usage: Main [--demo] [--db path]");
    }
    open(demo, custom);
  }

  public static void open(final boolean demo, final Path custom) {
    new Thread(
            () -> {
              try {
                Path file =
                    custom == null ? Paths.get("data", demo ? "demo.db" : "foodcare.db") : custom;
                FoodBankService service =
                    new FoodBankService(
                        new SqliteFoodBankRepository(file),
                        new FirstExpiryFirstOut(),
                        Clock.systemDefaultZone());
                if (demo) service.installDemo();
                SwingUtilities.invokeLater(() -> new FoodCareFrame(service, demo).setVisible(true));
              } catch (Exception e) {
                SwingUtilities.invokeLater(
                    () ->
                        JOptionPane.showMessageDialog(
                            null,
                            "FoodCare could not open its workspace.\n" + e.getMessage(),
                            "Startup error",
                            JOptionPane.ERROR_MESSAGE));
              }
            },
            "foodcare-startup")
        .start();
  }
}
