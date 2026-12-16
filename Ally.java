import java.awt.Dimension;

//#child
public class Ally extends Character
{
    private int atkMod;
    private int defMod;
    private int spdMod;
    
    public Ally(String name, String species, int[] stats, boolean exhaust, Dimension coords)
    {
        super(name, species, stats, exhaust, coords);

        switch (species)
        {
            case "generator":
            {
                super.setDamageType("crush");
                this.atkMod = 2;
                this.defMod = -1;
                this.spdMod = 0;
                this.setAtk(atkMod + this.getAtk());
                this.setDef(defMod + this.getDef());
                break;
            }
            case "icebox":
            {
                // high atk, def, low spd
                super.setDamageType("crush");
                this.atkMod = 2;
                this.defMod = 3;
                this.spdMod = -2;
                this.setAtk(atkMod + this.getAtk());
                this.setDef(defMod + this.getDef());
                this.setSpd(spdMod + this.getSpd());
                break;
            }
            case "kettle":
            {
                // high atk, spd, low def
                super.setDamageType("pierce");
                this.atkMod = 3;
                this.defMod = -2;
                this.spdMod = 1;
                this.setAtk(atkMod + this.getAtk());
                this.setDef(defMod + this.getDef());
                this.setSpd(spdMod + this.getSpd());
                break;
            }
            case "vacuum":
            {
                // high def, spd, low atk
                super.setDamageType("slice");
                this.atkMod = -2;
                this.defMod = 2;
                this.spdMod = 3;
                this.setAtk(atkMod + this.getAtk());
                this.setDef(defMod + this.getDef());
                this.setSpd(spdMod + this.getSpd());
                break;
            }
            case "toaster":
            {
                // low def
                super.setDamageType("slice");
                this.atkMod = 0;
                this.defMod = -2;
                this.spdMod = 0;
                this.setDef(defMod + this.getDef());
                break;
            }
            case "purifier":
            {
                // high spd, low def
                super.setDamageType("heal");
                this.atkMod = 0;
                this.defMod = -2;
                this.spdMod = 2;
                this.setDef(defMod + this.getDef());
                this.setSpd(spdMod + this.getSpd());
                break;
            }
            default:
            {
                super.setDamageType("");
                this.atkMod = 0;
                this.defMod = 0;
                this.spdMod = 0;
                break;
            }
        }
    }

    @Override
    public void moveTo(int newX, int newY)
    {
        super.moveTo(newX, newY);
        if (this.getCharSpecies().equals("generator") && Level.tiles[this.getX()][this.getY()].getTerrain().equals("victory"))
        {
            Animator.win();
        }
    }

    @Override
    public void die()
    {
        Level.allies.remove(this);
        super.die();
        if (this.getCharSpecies().equals("generator"))
        {
            Animator.lose();
        }
    }

    public int getAtkMod()
    {
        return atkMod;
    }

    public int getDefMod()
    {
        return defMod;
    }

    public int getSpdMod()
    {
        return spdMod;
    }
}