import javax.swing.*;
import java.awt.*;
import units.ResponseUnit;

public class StatusPanel extends JPanel {
    private int availableUnits = 0;
    private int busyUnits = 0;
    private int openIncidents = 0;

    public void update(int available, int busy, int open) {
        this.availableUnits = available;
        this.busyUnits = busy;
        this.openIncidents = open;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int barWidth = 65;
        int maxHeight = getHeight() - 60;
        int maxVal = Math.max(1, Math.max(availableUnits, Math.max(busyUnits, openIncidents)));

        // Available Units - green
        int h1 = (availableUnits * maxHeight) / maxVal;
        g2.setColor(new Color(76, 175, 80));
        g2.fillRect(20, getHeight() - 20 - h1, barWidth, h1);
        g2.setColor(Color.BLACK);
        g2.drawString("Available", 20, getHeight() - 5);
        g2.drawString(String.valueOf(availableUnits), 40, getHeight() - 25 - h1);

        // Busy Units - red
        int h2 = (busyUnits * maxHeight) / maxVal;
        g2.setColor(new Color(239, 83, 80));
        g2.fillRect(100, getHeight() - 20 - h2, barWidth, h2);
        g2.setColor(Color.BLACK);
        g2.drawString("Busy", 110, getHeight() - 5);
        g2.drawString(String.valueOf(busyUnits), 120, getHeight() - 25 - h2);

        // Open Incidents - orange
        int h3 = (openIncidents * maxHeight) / maxVal;
        g2.setColor(new Color(255, 167, 38));
        g2.fillRect(180, getHeight() - 20 - h3, barWidth, h3);
        g2.setColor(Color.BLACK);
        g2.drawString("Open Incidents", 165, getHeight() - 5);
        g2.drawString(String.valueOf(openIncidents), 200, getHeight() - 25 - h3);
    }
}