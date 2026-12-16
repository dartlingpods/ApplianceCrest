import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;


public class Level
{
    //#data
    public static int stage = FileHandler.getInitStage();
    public static Tile[][] tiles;
    public static String[] terrainList = {"grass", "trees", "mountain", "water", "bridge", "house", "victory"};
    public static ArrayList<Ally> allies = new ArrayList<>();
    public static ArrayList<Ally> alliesNewLevel = new ArrayList<>();
    public static ArrayList<Enemy> enemies = new ArrayList<>();
    public static int x;
    public static int y;
    public static int phase = 0; //0 = neutral playerphase, 1 = character selected to move, 2 = character selected to attack, 3 = enemyphase
    public static boolean debug = false;
    public static Character selectedCharacter;
    public static JLabel selection;
    public static int buttonCode;
    public static JLabel buttonSelection;
    public static JTextPane attackButton;
    public static JFrame gameWindow = new JFrame("Appliance Crest");
    public static JLayeredPane world;
    public static JScrollPane scrollPane;
    public static JLayeredPane menu;
    public static JPanel textbox;
    public static JTextArea textlabel;


    // @authors Jason Guo, Gavin Ruan
    // fileloaders (tile and character): Jason Guo
    // viewport movement and event handling: Gavin Ruan
    // @date June 10th
    public Level(int cols, int rows)
    {
        world = new JLayeredPane();
        scrollPane = new JScrollPane(world);
        menu = new JLayeredPane();
        tiles = new Tile[cols][rows];
        textbox = new JPanel();
        textlabel = new JTextArea();


        // gameframe, window settings
        gameWindow.setSize(960 + 7 + 7, 640 + 30 + 7); // accounting for insets: 7 on all sides and 30 for title bar
        gameWindow.setLocationRelativeTo(null);
        gameWindow.setLayout(null);
        gameWindow.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        world.setPreferredSize(new Dimension(cols * 64, rows * 64));


        //scrollpane/viewport setup
        scrollPane.setPreferredSize(new Dimension(960, 640));
        scrollPane.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_NEVER);
        gameWindow.setContentPane(scrollPane); // replaces gameWindow contentpane

        generateWorld(cols, rows);

        // menu setup
        menu.setBackground(Color.red);
        menu.setSize(140, 500);
        menu.setVisible(false);
        world.add(menu);
        world.setComponentZOrder(menu, 0);

        menu.add(makeButton("Stats", 0));
        menu.add(makeButton("Wait", 100));
        attackButton = makeButton("Attack", 200);
        menu.add(attackButton);
       
        selection = new JLabel(new ImageIcon(Tile.loadImage("selection", 64, 64)));
        selection.setLocation(x * 64, y * 64);
        selection.setSize(64, 64);
        world.add(selection);
        world.setComponentZOrder(selection, 0);


        buttonSelection = new JLabel(new ImageIcon(Tile.loadImage("selection", 140, 60)));
        buttonSelection.setSize(140, 60);
        menu.add(buttonSelection);
        menu.setComponentZOrder(buttonSelection, 0);
        menu.setVisible(false);


        // textbox setup
        textbox.setLayout(null);
        textbox.setBackground(Color.lightGray);
        textbox.setBorder(new LineBorder(Color.blue, 4, true));
        textbox.setSize(300, 70);
        textbox.add(textlabel);
        textlabel.setEditable(false);
        textlabel.setFocusable(false);
        textlabel.setLineWrap(true);
        textlabel.setWrapStyleWord(true);
        textlabel.setOpaque(false);
        textlabel.setBounds(10, 10, 280, 50);
        textlabel.setFont(new Font("High Tower Text", Font.BOLD, 22));
        textlabel.setForeground(Color.black);
        textbox.setVisible(false);
        world.add(textbox);
        world.setComponentZOrder(textbox, 0);

        //#input
        gameWindow.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed (KeyEvent e) {
                switch (phase) {
                    case 0:
                    case 1:
                    case 4:
                        int dx = 0;
                        int dy = 0;
                        Point newSpot = scrollPane.getViewport().getViewPosition();
                        Rectangle view = scrollPane.getViewport().getViewRect();
                        Point viewCenter = new Point((int)(view.getCenterX() - 30.5), (int)(view.getCenterY() - 30.5));
                        //#conditional
                        if (e.getKeyCode() == KeyEvent.VK_LEFT && x > 0)
                        {
                            if (x < viewCenter.x/64 - 3 && x > 3) {dx = -64;}
                            x--;
                        } else if (e.getKeyCode() == KeyEvent.VK_RIGHT && x < cols - 1)
                        {
                            if (x > viewCenter.x/64 + 3 && x < cols - 4) {dx = 64;}
                            x++;
                        } else if (e.getKeyCode() == KeyEvent.VK_UP && y > 0)
                        {
                            if (y < viewCenter.y/64 - 2 && y > 1) {dy = -64;}
                            y--;
                        } else if (e.getKeyCode() == KeyEvent.VK_DOWN && y < rows - 1)
                        {
                            if (y > viewCenter.y/64 + 2 && y < cols - 2) {dy = 64;}
                            y++;
                        }   selection.setLocation(x * 64, y * 64);
                        newSpot.translate(dx, dy);
                        scrollPane.getViewport().setViewPosition(newSpot);
                        break;
                    case 2:
                        if (e.getKeyCode() == KeyEvent.VK_UP)
                        {
                            buttonCode --;
                        } else if (e.getKeyCode() == KeyEvent.VK_DOWN)
                        {
                            buttonCode ++;
                        }
                        if (!Pathfinder.potentialVictims.isEmpty())
                        {
                            buttonCode = (buttonCode + 3) % 3; //no ℤ/3ℤ ring structure in java.... this workaround is pretty funny though
                        }
                        else
                        {
                            buttonCode = (buttonCode + 2) % 2; //ℤ/2ℤ
                        }
                        buttonSelection.setLocation(0, 100 * buttonCode);
                        menu.repaint();
                        break;
                    case 3:
                        if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_DOWN)
                        {
                            Pathfinder.victimOrder = (Pathfinder.victimOrder + 1) % Pathfinder.potentialVictims.size();
                            Character victim = Pathfinder.potentialVictims.get(Pathfinder.victimOrder);
                            x = victim.getX();
                            y = victim.getY();
                            if (selectedCharacter.getCharSpecies().equals("purifier"))
                            {
                            showText("You: " + selectedCharacter.getHp() + "/" + selectedCharacter.getMaxHp() +
                             "\sPatient: " + victim.getHp() + "/" + victim.getMaxHp() +
                             "\nProjected Healing: " + Math.max(0, (selectedCharacter.getAtk() - victim.getDef())));
                            }
                            else
                            {
                                showText("You: " + selectedCharacter.getHp() + "/" + selectedCharacter.getMaxHp() +
                                     "\sEnemy: " + victim.getHp() + "/" + victim.getMaxHp() +
                                     "\nProjected Dmg: " + Math.max(0, (selectedCharacter.getAtk() - victim.getDef())));
                            }
                            selection.setLocation(x * 64, y * 64);
                            world.repaint();
                        }
                    default:
                        break;
                }
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_D:
                        //#debug
                        debug = true;
                        showText("Debug mode activated; world reshaper enabled.");
                        //edit world with keys. G - grass, M - mountain, W - water, T - trees, B - bridge, V - victory
                        for (Ally ally : allies)
                        {
                            ally.setAtk(100);
                            ally.setHp(100);
                            ally.setSpd(10);
                            ally.setRange(5);
                        }
                        break;
                    case KeyEvent.VK_Z, KeyEvent.VK_ENTER:
                        progressPhase();
                        break;
                    case KeyEvent.VK_X, KeyEvent.VK_BACK_SPACE:
                        regressPhase();
                        break;
                    case KeyEvent.VK_C:
                        if (phase == 0)
                        {
                            phase = 4;
                            progressPhase();
                        }
                            break;
                }
                if (debug)
                {
                    switch (e.getKeyCode()) {
                        case KeyEvent.VK_G:
                            tiles[x][y].setTerrain("grass");
                            break;
                        case KeyEvent.VK_M:
                            tiles[x][y].setTerrain("mountain");
                            break;
                        case KeyEvent.VK_W:
                            tiles[x][y].setTerrain("water");
                            break;
                        case KeyEvent.VK_H:
                            tiles[x][y].setTerrain("house");
                            break;
                        case KeyEvent.VK_T:
                            tiles[x][y].setTerrain("trees");
                            break;
                        case KeyEvent.VK_B:
                            tiles[x][y].setTerrain("bridge");
                            break;
                        case KeyEvent.VK_V:
                            tiles[x][y].setTerrain("victory");
                            break;
                    }
                }
                world.repaint();
            }
        });

        tutorial();
        gameWindow.setVisible(true);
    }


    public static void regenerateWorld(int cols, int rows) {
        phase = 0;
        alliesNewLevel.clear();
        for (Ally ally : allies)
        {
            alliesNewLevel.add(ally);
        }
        FileHandler.clearFile("save.txt");
        allies.clear();
        enemies.clear();
        Pathfinder.clear();
        x = 0;
        y = 0;
        for (int col = 0; col < cols; col++)
        {
            for (int row = 0; row < rows; row++)
            {
                Tile thisTile = tiles[col][row];
                if (thisTile.getCharacterHere() != null)
                {
                    world.remove(thisTile.getCharacterHere().getCharSprite());
                    world.remove(thisTile.getCharacterHere().getOverlay());
                    thisTile.setCharacterHere(null);
                }
                world.remove(thisTile.getSprite());
                world.remove(thisTile.getOverlay());
                tiles[col][row] = null;
            }
        }

        scrollPane.getViewport().setViewPosition(new Point(0, 0));
        generateWorld(cols, rows);

        world.setComponentZOrder(selection, 0);
        world.setComponentZOrder(menu, 0);
    }


    public static void generateWorld(int cols, int rows) {
        FileHandler.setParsedMap();
        FileHandler.setCharDataList();
        // gridmaker
        for (int col = 0; col < cols; col++)
        {
            for (int row = 0; row < rows; row++)
            {
                //#object
                Tile newTile = new Tile(row, col, terrainList[FileHandler.terrainInfo(row, col)]);
                tiles[col][row] = newTile;
                world.add(newTile.getOverlay());
                world.add(newTile.getSprite());
            }
        }

        // character loader
        for (int i = 0; i < FileHandler.characterCount(); i++)
        {
                        if ("generator icebox kettle vacuum toaster purifier".contains(FileHandler.readCharSpecies(i)))
            {
                Ally unit = new Ally(FileHandler.readCharName(i),
                                    FileHandler.readCharSpecies(i),
                                    FileHandler.readCharStats(i),
                                    FileHandler.readExhaustion(i),
                                    FileHandler.readCharPosition(i));
               
                if (phase != 0 && alliesNewLevel.contains(unit) || phase == 0)
                {
                    allies.add(unit);
                    world.add(unit.getCharSprite());
                    world.add(unit.getOverlay());
                    unit.toggleExhaustion(unit.isExhausted());
                    world.setComponentZOrder(unit.getCharSprite(), 3);
                    world.setComponentZOrder(unit.getOverlay(), 2);
                    tiles[(int) unit.getXY().getWidth()][(int) unit.getXY().getHeight()].setCharacterHere(unit);
                }
            }

            else if ("engine chest pot broom harp".contains(FileHandler.readCharSpecies(i)))
            {
                Enemy unit = new Enemy(FileHandler.readCharName(i),
                                       FileHandler.readCharSpecies(i),
                                       FileHandler.readCharStats(i),
                                       FileHandler.readExhaustion(i),
                                       FileHandler.readCharPosition(i));
                enemies.add(unit);
                world.add(unit.getCharSprite());
                world.add(unit.getOverlay());
                world.setComponentZOrder(unit.getCharSprite(), 3);
                world.setComponentZOrder(unit.getOverlay(), 2);
                tiles[(int) unit.getXY().getWidth()][(int) unit.getXY().getHeight()].setCharacterHere(unit);
            }
            else
            {
                System.out.println("ERROR During ally/enemy creation");
            }
        }
    }


    // @author: Gavin Ruan
    public void progressPhase() {
        Rectangle view = scrollPane.getViewport().getViewRect();
        Point viewCenter = new Point((int)(view.getCenterX() - 30.5), (int)(view.getCenterY() - 30.5));
        if (phase == 0 && tiles[x][y].getCharacterHere() != null)
        {
            selectedCharacter = tiles[x][y].getCharacterHere();
            Pathfinder.showRadius(x, y, selectedCharacter.getSpd() + 1, selectedCharacter.getRange());
            if (x >= viewCenter.getX()/64)
            {
                textbox.setLocation((int)viewCenter.getX() - 400, (int)viewCenter.getY() - 100);
            }
            else
            {
                textbox.setLocation((int)viewCenter.getX() + 170, (int)viewCenter.getY() - 100);
            }
            showText(titleCase(selectedCharacter.getCharName()) + "\n" + titleCase(selectedCharacter.getCharSpecies()));
            phase ++;
        }
        else if (phase == 1 && Pathfinder.tileValues[x][y] == 1 && (tiles[x][y].getCharacterHere() == null || tiles[x][y].getCharacterHere() == selectedCharacter) && allies.contains(selectedCharacter) && !selectedCharacter.isExhausted())
        {
            if (x >= viewCenter.getX()/64)
            {
                menu.setLocation((int)viewCenter.getX() - 400, (int)viewCenter.getY());
                textbox.setLocation((int)viewCenter.getX() - 400, (int)viewCenter.getY() - 100);
            }
            else
            {
                menu.setLocation((int)viewCenter.getX() + 330, (int)viewCenter.getY());
                textbox.setLocation((int)viewCenter.getX() + 170, (int)viewCenter.getY() - 100);
            }
            showText("Select Action:");
            menu.setVisible(true);


            selectedCharacter.moveTo(x, y);
            Pathfinder.showRadius(x, y, 1, selectedCharacter.getRange());
            Pathfinder.identifyVictims(selectedCharacter);
            if (!Pathfinder.potentialVictims.isEmpty())
            {
                buttonCode = 2;
                attackButton.setVisible(true);
                buttonSelection.setLocation(0, 200);
            }
            else
            {
                buttonCode = 1;
                attackButton.setVisible(false);
                buttonSelection.setLocation(0, 100);    
            }
            menu.repaint();
            phase ++;
        }
        else if (phase == 2)
        {
            switch (buttonCode)
            {
                case 0: //stats
                    Pathfinder.clear();
                    showText("HP: " + selectedCharacter.getHp() + "/" + selectedCharacter.getMaxHp() +
                             "\nATK: " + selectedCharacter.getAtk() +
                             "\sDEF: " + selectedCharacter.getDef() +
                             "\sSPD: " + selectedCharacter.getSpd());
                    phase = -1;
                    break;
                case 1: //wait
                    Pathfinder.clear();
                    selectedCharacter.toggleExhaustion(true);
                    phase = 0;
                    hideText();
                    confirmExhaustion();
                    FileHandler.writeSave();
                    break;
                case 2: //attack
                    phase ++;
                    Character victim = Pathfinder.potentialVictims.get(0);
                    if (selectedCharacter.getCharSpecies().equals("purifier"))
                    {
                        showText("You: " + selectedCharacter.getHp() + "/" + selectedCharacter.getMaxHp() +
                             "\sPatient: " + victim.getHp() + "/" + victim.getMaxHp() +
                             "\nProjected Healing: " + Math.max(0, (selectedCharacter.getAtk() - victim.getDef())));
                    }
                    else
                    {
                        showText("You: " + selectedCharacter.getHp() + "/" + selectedCharacter.getMaxHp() +
                             "\sEnemy: " + victim.getHp() + "/" + victim.getMaxHp() +
                             "\nProjected Dmg: " + Math.max(0, (selectedCharacter.getAtk() - victim.getDef())));
                    }
                    x = victim.getX();
                    y = victim.getY();
                    selection.setLocation(x * 64, y * 64);
                    world.repaint();
                    break;
            }
            menu.setVisible(false);
        }
        else if (phase == 3)
        {
            if ("purifier aloe".contains(selectedCharacter.getCharSpecies()))
            {
                selectedCharacter.heal(tiles[x][y].getCharacterHere());
            }
            else
            {
                selectedCharacter.attack(tiles[x][y].getCharacterHere(), false);
            }
            Pathfinder.clear();
            FileHandler.writeSave();
            selectedCharacter.toggleExhaustion(true);
            phase = 0;
            confirmExhaustion();
        }
        else if (phase == 4)
        {
            for (Ally ally : allies)
            {
                ally.toggleExhaustion(false);
            }
            Animator.raid();
        }
        else if (phase == -1)
        {
            phase = 2;
            menu.setVisible(true);
            hideText();
        }
        else if (phase == -8)
        {
            showText("Welcome to ApplianceCrest!");
            phase++;
        }
        else if (phase == -7)
        {
            showText("Move your units to defeat the enemy units in combat.");
            phase++;
        }
        else if (phase == -6)
        {
            showText("Be careful! If your Generator dies, you lose.");
            phase++;
        }
        else if (phase == -5)
        {
            showText("Capture the objective under the opposing Engine to win.");
            phase++;
        }
        else if (phase == -4)
        {
            showText("There are 3 levels in total. Allies will not be revived!");
            phase++;
        }
        else if (phase == -3)
        {
            showText("End turns with (C). Debug mode (D) makes you strong.");
            phase++;
        }
        else if (phase == -2)
        {
            hideText();
            phase = 0;
        }
        //System.out.println("current phase: " + phase);
    }


    public void regressPhase() {
        switch (phase) {
            case -1:
                phase = 2;
                menu.setVisible(true);
                hideText();
                break;
            case 1:
                Pathfinder.clear();
                phase = 0;
                hideText();
                break;
            case 2:
                menu.setVisible(false);
                Pathfinder.clear();
                selectedCharacter.toggleExhaustion(true);
                phase = 0;
                hideText();
                break;
            default:
                break;
        }
    }


    public void confirmExhaustion()
    {
        for (Character ally : allies)
        {
            if (!ally.isExhausted())
            {
                return;
            }
        }
        phase = 4;
        progressPhase();
    }


  public static void showText(String text)
    {
        textlabel.setText(text);
        textbox.setVisible(true);
    }


    public static void hideText()
    {
        textlabel.setText("");
        textbox.setVisible(false);
    }


    public String titleCase(String word)
    {
        return word.substring(0, 1).toUpperCase() + word.substring(1);
    }
    
    public static JTextPane makeButton(String text, int y)
    {
        JTextPane textPane = new JTextPane();
        textPane.setText(text);
        textPane.setFont(new Font("High Tower Text", Font.BOLD, 22));
        textPane.setFocusable(false);
        textPane.setBackground(Color.LIGHT_GRAY);
        textPane.setBorder(new LineBorder(Color.blue, 4, true));
        textPane.setSize(140, 60);
        textPane.setLocation(0, y);
        StyledDocument doc = textPane.getStyledDocument();
        SimpleAttributeSet center = new SimpleAttributeSet();
        StyleConstants.setAlignment(center, StyleConstants.ALIGN_CENTER);
        doc.setParagraphAttributes(0, doc.getLength(), center, false);
        return textPane;
    }

    public static void tutorial()
    {
        Level.phase = -8;
        textbox.setLocation(330, 550);
        showText("Arrow keys to navigate. Z to interact, X to cancel.");
    }
}







