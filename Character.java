import java.awt.Color;
import java.awt.Dimension;
import java.awt.Image;
import java.awt.event.ActionEvent;
import javax.swing.*;

//#parent
//#define character object that gives every unit in the game their stats, sprites, and other properties
public class Character
{
    // constants should probably be final; save for debug mode
    //#instancefield
    //#constructor
    private String charName;
    private String charSpecies;
    private int maxhp;
    private int hp;
    private int atk;
    private int def;
    private int spd;
    private int range;
    private int x;
    private int y;
    private boolean exhausted;
    private JLabel charSprite;
    private ImageIcon charImage;
    private JLabel overlay;
    private String damageType;
   
    public Character(String name, String species, int[] stats, boolean exhaust, Dimension coords)
    {
        this.charName = name;
        this.charSpecies = species;
        this.maxhp = stats[0];
        this.hp = stats[1];
        this.atk = stats[2];
        this.def = stats[3];
        this.spd = stats[4];
        this.range = stats[5];
        this.exhausted = exhaust;
        this.x = (int) coords.getWidth();
        this.y = (int) coords.getHeight();

        this.charSprite = new JLabel();
        this.charImage = new ImageIcon(loadImage(charSpecies, Tile.get_TILE_SIZE(), Tile.get_TILE_SIZE()));
        charSprite.setSize(Tile.get_TILE_SIZE(), Tile.get_TILE_SIZE());
        charSprite.setIcon(charImage);
        charSprite.setLocation(x * Tile.get_TILE_SIZE(), y * Tile.get_TILE_SIZE());
        this.overlay = new JLabel();
        overlay.setOpaque(true);
        overlay.setBackground(new Color(0, 0, 0, 0));
        overlay.setLocation(x * Tile.get_TILE_SIZE(), y * Tile.get_TILE_SIZE());
        overlay.setSize(Tile.get_TILE_SIZE(), Tile.get_TILE_SIZE());
    }

    public Image loadImage(String name, int width, int height)
    {
        return new ImageIcon("SpriteFolder/" + name + ".png").getImage().getScaledInstance(width, height, Image.SCALE_DEFAULT);
    }

    public void moveTo(int newX, int newY)
    {
        Level.tiles[x][y].setCharacterHere(null);
        this.x = newX;
        this.y = newY;
        this.charSprite.setLocation(x * Tile.get_TILE_SIZE(), y * Tile.get_TILE_SIZE());
        this.overlay.setLocation(x * Tile.get_TILE_SIZE(), y * Tile.get_TILE_SIZE());
        Level.tiles[x][y].setCharacterHere(this);
    }

    //#math
    public void attack(Character other, boolean isCounter)
    {
        int randint = (int) (Math.random() * 100);
        
        // damage triangle and damage calculations
        // greater hit chance, 7%
        //#equals we never needed to compare the entirety of two objects, only one or two properties at a time 
        if (randint >= 5 && randint < 15 &&
            this.damageType.equals("crush") && other.damageType.equals("slice"))
        {
            randint += 7;
        }
        // crits, 3% split
        else if (randint >= 5 && randint < 8 &&
                 this.damageType.equals("slice") && other.damageType.equals("pierce"))
        {
            randint -= 3;
        }
        // greater hit chance, 3% split
        else if (randint >= 12 && randint < 15 &&
                 this.damageType.equals("slice") && other.damageType.equals("pierce"))
        {
            randint += 3;
        }
        // greater crit chance, 5%
        else if (randint >= 5 && randint < 10 &&
                 this.damageType.equals("pierce") && other.damageType.equals("crush"))
        {
            randint -= 5;
        }

        if (randint < 5) // critical hit, damage *3, 5%
        {
            other.hp -= Math.max(0, (this.atk - other.def) * 3);
            Level.showText("Critical Hit!\n" + Math.max(0, 
                    (this.atk - other.getDef()) * 3) + " damage!");
        }
        else if (randint < 15) // miss, damage = 0, 10%
        {
            other.hp -= 0;
            Level.showText("Missed!\n0 damage!");
        }
        else // normal hit, 85%
        {
            other.hp -= Math.max(0, this.atk - other.def);
            Level.showText("Strike!\n" + Math.max(0, 
                        (this.atk - other.def)) + " damage!");
        }

        other.toggleOverlay(2);
        Animator.tremble(other);
        Timer counterattackDelay = new Timer(700, (ActionEvent e) ->
        {
            Level.hideText();
            if (other.hp <= 0)
            {
                other.die();
            }
            else
            {
                if (!isCounter && Math.abs(other.getX() - this.x) + Math.abs(other.getY() - this.y) <= other.getRange() && !this.getCharSpecies().equals("purifier"))
                {
                    other.attack(this, true);
                }
            }
        });
        counterattackDelay.setRepeats(false);
        counterattackDelay.start();
    }

    public void heal(Character other)
    {
        Animator.renew(other);
        other.hp += this.atk;
        if (other.hp > other.maxhp)
        {
            other.hp = other.maxhp;
        }
        Level.hideText();
    }

    public void die()
    {
        Level.world.remove(this.charSprite);
        Level.world.remove(this.overlay);
        Level.tiles[x][y].setCharacterHere(null);
        Level.world.repaint();
        FileHandler.writeSave();
    }

    public void toggleOverlay(int code)
    {
        switch (code) {
            case 0: //cool fall-through thing
                overlay.setVisible(false);
                break;
            case 1: //exhausted
                overlay.setVisible(true);
                overlay.setBackground(new Color(128, 128, 128, 100));
                break;
            case 2: //attacked
                overlay.setVisible(true);
                overlay.setBackground(new Color(255, 100, 100, 100));
                break;
            case 3: //healed
                overlay.setVisible(true);
                overlay.setBackground(new Color(0, 200, 200, 100));
                break;
        }
        overlay.repaint();
        Level.world.repaint();
    }

    // getters
    //#get
    public String getCharName()
    {
        return this.charName;
    }

    public String getCharSpecies()
    {
        return this.charSpecies;
    }

    public int getMaxHp()
    {
        return this.maxhp;
    }

    public int getHp()
    {
        return this.hp;
    }

    public int getAtk()
    {
        return this.atk;
    }
    
    public int getDef()
    {
        return this.def;
    }
    
    public int getSpd()
    {
        return this.spd;
    }

    public int getRange()
    {
        return this.range;
    }

    public Dimension getXY()
    {
        return new Dimension(this.x, this.y);
    }

    public int getX()
    {
        return this.x;
    }

    public int getY()
    {
        return this.y;
    }

    public boolean isExhausted()
    {
        return this.exhausted;
    }

    public JLabel getCharSprite()
    {
        return this.charSprite;
    }

    public ImageIcon getCharImage()
    {
        return this.charImage;
    }

    public JLabel getOverlay() {
        return this.overlay;
    }

    // setters
    //#set
    //#instancemethod
    public void setCharName(String name)
    {
        this.charName = name;
    }

    public void setCharSpecies(String species)
    {
        this.charSpecies = species;
    }

    public void setMaxHp(int newMaxHp)
    {
        this.maxhp = newMaxHp;
    }

    public void setHp(int newHp)
    {
        this.hp = newHp;
    }

    public void setAtk(int newAtk)
    {
        this.atk = newAtk;
    }

    public void setDef(int newDef)
    {
        this.def = newDef;
    }

    public void setSpd(int newSpd)
    {
        this.spd = newSpd;
    }

    public void setRange(int newRange)
    {
        this.range = newRange;
    }

    public void setDamageType(String newDamageType)
    {
        this.damageType = newDamageType;
    }

    public void toggleExhaustion(boolean code)
    {
        this.exhausted = code;
        if (code)
        {
            toggleOverlay(1);
        }
        else
        {
            toggleOverlay(0);  
        }
    }

    public void setCharSpriteImage(String species)
    {
        this.charSprite.setIcon(new ImageIcon(loadImage(species, Tile.get_TILE_SIZE(), Tile.get_TILE_SIZE())));
    }

    //#tostring
    public String toString()
    {
        return "Name: " + charName + "\n" +
               "Species: " + charSpecies + "\n" +
               "Max HP: " + maxhp + "\n" +
               "HP: " + hp + "\n" +
               "ATK: " + atk + "\n" +
               "DEF: " + def + "\n" +
               "SPD: " + spd + "\n" +
               "RNG: " + range + "\n" +
               "Exhausted? " + exhausted + "\n" +
               "x: " + x + "\n" +
               "y: " + y;
    }
}