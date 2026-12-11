package foodcare.domain;

public final class Activity {
  private final String id, time, action, detail;

  public Activity(String id, String time, String action, String detail) {
    this.id = id;
    this.time = time;
    this.action = action;
    this.detail = detail;
  }

  public String getId() {
    return id;
  }

  public String getTime() {
    return time;
  }

  public String getAction() {
    return action;
  }

  public String getDetail() {
    return detail;
  }
}
