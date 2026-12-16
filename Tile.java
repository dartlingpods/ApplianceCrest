import java.awt.Color;
import java.awt.Image;
import javax.swing.*;

//#define
public class Tile
{
    final private static int TILE_SIZE = 64;
    private JLabel sprite;
    private ImageIcon spriteImage;
    private JLabel overlay;
    private String terrain;
    private Character characterHere;

    // @author Gavin Ruan
    // @date June 5th
    public Tile(int row, int col, String terrain)
    {
        this.terrain = terrain;
        this.sprite = new JLabel();
        this.spriteImage = new ImageIcon(loadImage(terrain, TILE_SIZE, TILE_SIZE));
        sprite.setIcon(spriteImage);
        sprite.setLocation(col * TILE_SIZE, row * TILE_SIZE);
        sprite.setSize(TILE_SIZE, TILE_SIZE);
        this.overlay = new JLabel();
        overlay.setOpaque(true);
        overlay.setBackground(new Color(0, 0, 0, 0));
        overlay.setLocation(col * TILE_SIZE, row * TILE_SIZE);
        overlay.setSize(TILE_SIZE, TILE_SIZE);
    }

    // @author Gavin Ruan
    // @date June 3rd
    public static Image loadImage(String name, int width, int height)
    {
        return new ImageIcon("SpriteFolder/" + name + ".png").getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT);
    }

    // @author Jason Guo, for all getters and setters
    // @date June 3rd
    public static int get_TILE_SIZE()
    {
        return TILE_SIZE;
    }

    public JLabel getSprite()
    {
        return this.sprite;
    }

    public ImageIcon getSpriteImage()
    {
        return this.spriteImage;
    }

    public void setSpriteImage(Image newImage) {
        this.spriteImage.setImage(newImage.getScaledInstance(TILE_SIZE, TILE_SIZE, Image.SCALE_DEFAULT));
        this.sprite.repaint();
    }
   
    public String getTerrain()
    {
        return this.terrain;
    }

    public void setSprite(String name)
    {
        sprite.setIcon(new ImageIcon(loadImage(name, 64, 64)));
    }

    public void setTerrain(String type)
    {
        this.terrain = type;
        setSprite(terrain);
    }

    public Character getCharacterHere() {
        return characterHere;
    }

    public void setCharacterHere(Character guy) {
        this.characterHere = guy;
    }

    // @author Gavin Ruan
    // @date June 4th
    public JLabel getOverlay() {
        return this.overlay;
    }

    // @author Gavin Ruan
    // @date June 4th
    public void toggleState (int code) {
        switch (code) {
            case 0: //cool fall-through thing
            case -1:
                overlay.setVisible(false);
                break;
            case 1:
                overlay.setVisible(true);
                overlay.setBackground(new Color(100, 100, 255, 100));
                break;
            case 2:
                overlay.setVisible(true);
                overlay.setBackground(new Color(255, 100, 100, 100));
                break;
            case 3:
                overlay.setVisible(true);
                overlay.setBackground(new Color(0, 200, 200, 100));
                break;
        }
        overlay.repaint();
    }
}
