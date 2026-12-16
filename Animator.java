import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.*;


public class Animator {


    public static void tremble(Character victim) {
        victim.toggleOverlay(2);
        Point newSpot = Level.scrollPane.getViewport().getViewPosition();
        newSpot.translate(10, 10);
        Level.scrollPane.getViewport().setViewPosition(newSpot);
        Timer untrembleTimer = new Timer(50, (ActionEvent e) -> {
            newSpot.translate(-10, -10);
            Level.scrollPane.getViewport().setViewPosition(newSpot);
            if (victim.isExhausted())
            {
                victim.toggleOverlay(1);
            } else {
                victim.toggleOverlay(0);
            }
        });
        untrembleTimer.setRepeats(false);
        untrembleTimer.start();
    }


    public static void renew (Character patient) {
        patient.toggleOverlay(3);
        Timer ungreenTimer = new Timer(500, (ActionEvent e) -> {
            if (patient.isExhausted())
            {
                patient.toggleOverlay(1);
            } else {
                patient.toggleOverlay(0);
            }      
        });
        ungreenTimer.setRepeats(false);
        ungreenTimer.start();
    }


    public static void raid() {
        unfurl ("ENEMY PHASE", new Color(255, 100, 100, 100));
        Timer[] timer = new Timer[1];
        int[] i = {0}; //"local variables defined inside an enclosing scope must be final" okay man have an 1-element int[] array instead of an int. is that what you want
        timer[0] = new Timer(800, e -> {
            if (i[0] < Level.enemies.size()) {
                if (!Level.enemies.get(i[0]).isExhausted())
                {
                    Level.enemies.get(i[0]).seekAndApproach();
                }
                i[0]++;
            } else {
                timer[0].stop();
                for (Enemy enemy : Level.enemies)
                {
                    enemy.toggleExhaustion(false);
                }
                unfurl ("PLAYER PHASE", new Color(100, 100, 255, 100));
                Level.phase = 0;
            }
        });
        timer[0].start();
    }


    public static void unfurl(String words, Color color) {
        Point origin = Level.scrollPane.getViewport().getViewPosition();
        origin.translate(960, 320);
        JLabel banner = new JLabel(words, SwingConstants.CENTER);
        banner.setFont(new Font("Calibri", Font.BOLD, 50));
        banner.setBackground(color);
        banner.setOpaque(true);
        banner.setSize(1000, 100);
        banner.setLocation(origin);
        Level.world.add(banner);
        Level.world.setComponentZOrder(banner, 0);
        Timer movementTimer1 = new Timer(30, (ActionEvent e) -> {
            origin.translate(-100, 0);
            banner.setLocation(origin);
        });
        movementTimer1.setRepeats(true);
        movementTimer1.start();
        Timer stopTimer1 = new Timer(350, (ActionEvent e) -> {
            movementTimer1.stop();
            Timer stopTimer2 = new Timer(400, (ActionEvent ee) -> {
                Level.world.remove(banner);
                Level.world.repaint();
            });
            stopTimer2.setRepeats(false);
            stopTimer2.start();
        });
        stopTimer1.setRepeats(false);
        stopTimer1.start();
    }


    public static void win()
    {
        Level.stage++;
        Level.menu.setVisible(false);
        Level.hideText();
        unfurl("YOU WIN!!", new Color(255, 255, 0, 100));
        Timer nextLevelTimer = new Timer(1000, (ActionEvent e) -> {
            switch (Level.stage)
            {
                case 1:
                case 2:
                    Dimension newSize = FileHandler.findDimensions();
                    Level.regenerateWorld((int) newSize.getWidth(),
                                          (int) newSize.getHeight());
                    break;
                case 3:            
                    unfurl("FINAL VICTORY!!", new Color(255, 255, 0, 100));
                    FileHandler.resetStage();
                    FileHandler.clearFile("save.txt");
                default:
                    System.out.println("yippee");
                    break;
            }
        });
        FileHandler.writeSave();
        nextLevelTimer.setRepeats(false);
        nextLevelTimer.start();
    }


    public static void lose()
    {
        Timer loseTimer = new Timer(3000, (ActionEvent e) -> {
            unfurl("YOU LOSE..", new Color(0, 0, 0, 200));
            FileHandler.resetStage();
            FileHandler.clearFile("save.txt");
        });
        loseTimer.setRepeats(false);
        loseTimer.start();
    }
}