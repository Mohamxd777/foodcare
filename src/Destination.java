public class Destination {
    private String destinationName;

    public Destination() {
        this.destinationName = "General Sadaqah";
    }
    //bec it has a validation test in setter
    public Destination(String destinationName) {
        setDestinationName(destinationName);
    }

    public String getDestinationName() {
        return destinationName;
    }

    public void setDestinationName(String destinationName) {
        if (destinationName == null || destinationName.trim().isEmpty() || destinationName.contains("\n") || destinationName.contains("\r")) {
            throw new IllegalArgumentException("Invalid destination");
        } else {
            this.destinationName = destinationName;
        }
    }

    @Override
    public String toString() {
        return destinationName;
    }
}