import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Pathfinder
{
    //#staticfield
    public static int[][] tileValues;
    public static Tile[][] tiles = Level.tiles;
    public static boolean[][] visited;
    public static Queue<int[]> queue;
    public static ArrayList<int[]> potentialMoves = new ArrayList<>();
    public static ArrayList<Character> potentialVictims = new ArrayList<>();
    public static int victimOrder = 0;

    //dumbass reach method:
    public static void reach (int i, int j, int radius, int range) {
        if (i < 0 || i >= ApplianceCrest.getCols() || j < 0 || j >= ApplianceCrest.getRows() || visited[i][j])
            {
                return;
            }
            visited[i][j] = true;
            if (tiles[i][j].getTerrain().equals("mountain") || tiles[i][j].getTerrain().equals("house") || tiles[i][j].getTerrain().equals("water")) {
                tileValues[i][j] = -1;
                return;
            }

            if (radius <= 0)
            {
                tileValues[i][j] = 2; // attack tile
                if (range == 1) {
                    return;
                } else {
                    range -= 1;
                }
            } else {
                tileValues[i][j] = 1; // move tile
            }
            queue.add(new int[]{i - 1, j, radius - 1, range});
            queue.add(new int[]{i + 1, j, radius - 1, range});
            queue.add(new int[]{i, j - 1, radius - 1, range});
            queue.add(new int[]{i, j + 1, radius - 1, range});
            //add all neighbours to queue. any ineligible or already visited neighbours will be skipped early when it is their turn

    }

    //#staticmethod
    //#sort
    // dumbass radiate method:
    public static void radiate(int x, int y, int radius, int range) {
        //keep track of visited tiles to not waste cycles.
        //visited tiles will *always* be visited from the optimal radius
        //(ie. no visited tile will be recorded as taking 6 radius, when it could be reached in 5)
        //because the search begins at the center and strictly moves outward
        visited = new boolean[ApplianceCrest.getCols()][ApplianceCrest.getRows()];
        queue = new LinkedList<>();
        queue.add(new int[]{x, y, radius, range});

        while (!queue.isEmpty()) {
            int[] current = queue.poll();
            reach(current[0], current[1], current[2], current[3]);
            
        }
    }

    public static void showRadius(int x, int y, int radius, int range)
    {
        tileValues = new int[ApplianceCrest.getCols()][ApplianceCrest.getRows()];
        radiate(x, y, radius, range);
        for (int i = 0; i < ApplianceCrest.getCols(); i++)
        {
            for (int j = 0; j < ApplianceCrest.getRows(); j++)
            {
                if (tileValues[i][j] == 2 && Level.selectedCharacter.getCharSpecies().equals("purifier"))
                {
                    tiles[i][j].toggleState(3);
                }
                else
                {
                    tiles[i][j].toggleState(tileValues[i][j]);
                }
            }
        }
    }

    public static int[] seek(Enemy enemy)
    {
        potentialMoves.clear();
        for (Ally ally : Level.allies)
        {
            potentialMoves.add(new int[] {ally.getX(), ally.getY(), (int)Math.pow(enemy.getX() - ally.getX(), 2) + (int)Math.pow(enemy.getY() - ally.getY(), 2)});
            //System.out.println(ally.getX() + ", " + ally.getY() + ", " + ((int)Math.pow(enemy.getX() - ally.getX(), 2) + (int)Math.pow(enemy.getY() - ally.getY(), 2)) + " added to consideration");
        }
        return approach(enemy.getX(), enemy.getY(), findClosestPosition()[0], findClosestPosition()[1], enemy.getSpd(), enemy.getRange());
    }

    //#search
    public static int[] approach(int x, int y, int destinationX, int destinationY, int radius, int range)
    {
        potentialMoves.clear();
        tileValues = new int[ApplianceCrest.getCols()][ApplianceCrest.getRows()];
        radiate(x, y, radius, range);
        //#loop
        for (int i = 0; i < ApplianceCrest.getCols(); i++)
        {
            for (int j = 0; j < ApplianceCrest.getRows(); j++)
            {
                if (tileValues[i][j] == 1) {
                    potentialMoves.add(new int[] {i, j, (int)Math.pow(i - destinationX, 2) + (int)Math.pow(j - destinationY, 2)});
                }
            }
        }
        int m = findClosestPosition()[0];
        int n = findClosestPosition()[1];
        if (m == 3125) {
            m = x;
            n = y;
        }

        if (tileValues[m + 1][n] == 1 && tiles[m + 1][n].getCharacterHere() == null && m + 1 < ApplianceCrest.getCols())
        {
            return new int[]{m + 1, n};
        }
        else if (tileValues[m][n + 1] == 1 && tiles[m][n + 1].getCharacterHere() == null && n + 1 < ApplianceCrest.getRows())
        {
            return new int[]{m, n + 1};
        }
        else if (tileValues[m][n - 1] == 1 && tiles[m][n - 1].getCharacterHere() == null && n - 1 > 0)
        {
            return new int[]{m, n - 1};
        }
        else if (tileValues[m - 1][n] == 1 && tiles[m - 1][n].getCharacterHere() == null && m - 1 > 0)
        {
            return new int[]{m - 1, n};
        }
        else
        {
            return new int[]{x, y};
        }
    }

    public static int[] findClosestPosition() {
        int[] closestPosition = new int[]{3125, 3125, 3125};
        for (int[] potentialMove : potentialMoves) {
            if (potentialMove[2] < closestPosition[2]) {
                closestPosition = potentialMove;
            }
        }
        return closestPosition;
    }
        
    public static void identifyVictims(Character selectedCharacter)
    {
        potentialVictims.clear();
        //for loops check a square with side length 2 * range + 1. could be smaller but this at least guarantees every possible attack square is covered
        for (int i = selectedCharacter.getX() - selectedCharacter.getRange(); i < selectedCharacter.getX() + selectedCharacter.getRange() + 1; i++)
        {
            for (int j = selectedCharacter.getY() - selectedCharacter.getRange(); j < selectedCharacter.getY() + selectedCharacter.getRange() + 1; j++)
            {
                //System.out.println("now checking " + i + ", " + j);
                if (i >= 0 && i < ApplianceCrest.getCols() && j >= 0 && j < ApplianceCrest.getRows() &&
                    Pathfinder.tileValues[i][j] == 2 && tiles[i][j].getCharacterHere() != null)
                {
                    //System.out.println("there is a guy on " + i + ", " + j + " whose name is " + tiles[i][j].getCharacterHere().getCharName());
                    if ("purifier aloe".contains(selectedCharacter.getCharSpecies()) &&
                        tiles[i][j].getCharacterHere().getClass().equals(selectedCharacter.getClass()))
                    {
                        potentialVictims.add(tiles[i][j].getCharacterHere());
                        //System.out.println("there is a patient on " + i + ", " + j + " whose name is " + tiles[i][j].getCharacterHere().getCharName());
                    }
                    else if (!("purifier aloe".contains(selectedCharacter.getCharSpecies())) && !tiles[i][j].getCharacterHere().getClass().equals(selectedCharacter.getClass()))
                    {
                        //System.out.println("there is a victim on " + i + ", " + j + " whose name is " + tiles[i][j].getCharacterHere().getCharName());
                        potentialVictims.add(tiles[i][j].getCharacterHere());
                    }
                }
                else
                {
                    //System.out.println("there is nobody at " + i + ", " + j);
                }
            }
        }
    }

    public static void clear() {
        for (int i = 0; i < ApplianceCrest.getCols(); i++)
        {
            for (int j = 0; j < ApplianceCrest.getRows(); j++)
            {
                tiles[i][j].toggleState(-1);
            }
        }
    }
}