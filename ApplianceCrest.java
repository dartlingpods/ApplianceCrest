import java.awt.Dimension;

// #main
public class ApplianceCrest {
    private static Dimension dimensions = FileHandler.findDimensions();
    private static int cols = (int) dimensions.getWidth();
    private static int rows = (int) dimensions.getHeight();

    public static void main(String[] args) {
        Level game = new Level(cols, rows);
    }
    public static int getCols() {
        return cols;
    }
    public static int getRows() {
        return rows;
    }
}