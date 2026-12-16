import java.awt.Dimension;

//#child
public class Enemy extends Character
{
    public Enemy(String name, String species, int[] stats, boolean exhaust, Dimension coords)
    {
        super(name, species, stats, exhaust, coords);

        switch (species)
        {
            case "engine":
            {
                super.setDamageType("crush");
                break;
            }
            case "chest":
            {
                // high atk, def, low spd
                super.setDamageType("crush");
                break;
            }
            case "pot":
            {
                // high atk, spd, low def
                super.setDamageType("pierce");
                break;
            }
            case "broom":
            {
                // high def, spd, low atk
                super.setDamageType("slice");
                break;
            }
            case "harp":
            {
                // low def
                super.setDamageType("slice");
                break;
            }
            case "aloe":
            {
                // high spd, low def
                super.setDamageType("heal");
                break;
            }
            default:
            {
                super.setDamageType("");
                break;
            }
        }
    }

    public void seekAndApproach()
    {
        int[] destination = Pathfinder.seek(this);
        this.moveTo(destination[0], destination[1]);
        Pathfinder.radiate(this.getX(), this.getY(), 1, this.getRange());
        Pathfinder.identifyVictims(this);
        if (!Pathfinder.potentialVictims.isEmpty())
        {
            this.attack(Pathfinder.potentialVictims.get(0), false);
        }
        Pathfinder.clear();
        this.toggleExhaustion(true);
    }

    @Override
    public void die()
    {
        Level.enemies.remove(this);
        super.die();
    }
}