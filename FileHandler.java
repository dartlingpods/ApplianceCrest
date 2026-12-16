import java.awt.Dimension;
import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;


public class FileHandler
{
    private static ArrayList<ArrayList<Integer>> parsedMap;
    private static ArrayList<String[]> charDataList;
    private static int initStage = readInitStage();

    // find what stage the game is on
    //#filein
    public static int readInitStage()
    {
        int stageFileValue;
        try
        {
            File stageFile = new File("stage.txt");
            Scanner fileRead = new Scanner(stageFile);
            stageFileValue = fileRead.nextInt();
            fileRead.close();
        }
        catch (FileNotFoundException e)
        {
            //#error
            System.out.println("There was a problem finding the file:\n" + e);
            stageFileValue = 0;
        }

        return stageFileValue;
    }


    // map reader
    public static ArrayList<ArrayList<Integer>> readMap(String fileName)
    {
        ArrayList<ArrayList<Integer>> mapData = new ArrayList<ArrayList<Integer>>();
        try
        {
            File mapFile = new File(fileName);
            Scanner fileRead = new Scanner(mapFile);
            ArrayList<Integer> lineInts;
            String[] line;


            while (fileRead.hasNextLine())
            {
                lineInts = new ArrayList<Integer>();
                line = fileRead.nextLine().split(" ");


                for (String line1 : line) {
                    lineInts.add(Integer.valueOf(line1));
                }


                mapData.add(lineInts);
            }


            fileRead.close();
        }


        catch (FileNotFoundException e)
        {
            System.out.println("There was a problem finding the file:\n" + e);
        }


        return mapData;
    }


    public static Dimension findDimensions()
    {
        setParsedMap();
        setCharDataList();
        return new Dimension(parsedMap.get(0).size(), parsedMap.size());
    }


    public static int terrainInfo(int row, int col)
    {
        return parsedMap.get(row).get(col);
    }


    // load file handler
    public static ArrayList<String[]> readSave(String fileName)
    {
        ArrayList<String[]> parsedSave = new ArrayList<>();

        try
        {
            File saveFile = new File("save.txt");
            if (!saveFile.isFile())
            {
                System.out.println("No save file error... how did you get here");
            }
            if (saveFile.length() == 0)
            {
                saveFile = new File(fileName);
            }
            Scanner fileRead = new Scanner(saveFile);

            while (fileRead.hasNextLine())
            {
                parsedSave.add(fileRead.nextLine().split(" "));
            }

            fileRead.close();
        }


        catch (FileNotFoundException e)
        {
            System.out.println("There was a problem finding the file:\n" + e);
        }


        return parsedSave;
    }


    public static String readCharName(int index)
    {
        return charDataList.get(index)[0];
    }
   
    public static String readCharSpecies(int index)
    {
        return charDataList.get(index)[1];
    }


    public static int[] readCharStats(int index)
    {
        int[] stats = new int[6];


        for (int i = 0; i < 6; i++)
        {
            stats[i] = Integer.parseInt(charDataList.get(index)[i+2]);
        }


        return stats;
    }


    public static boolean readExhaustion(int index)
    {
        return Boolean.parseBoolean(charDataList.get(index)[8]);
    }


    public static Dimension readCharPosition(int index)
    {
        return new Dimension(Integer.parseInt(charDataList.get(index)[9]),
                             Integer.parseInt(charDataList.get(index)[10]));
    }


    public static int characterCount()
    {
        return charDataList.size();
    }

    public static int getInitStage()
    {
        return initStage;
    }

    // save file handler
    //#fileout
    public static void writeSave()
    {
        try
        {
            File saveFile = new File("save.txt");
            File stageFile = new File("stage.txt");
            PrintStream fileWrite = new PrintStream(saveFile);
            Ally thisAlly;
            Enemy thisEnemy;


            for (int i = 0; i < Level.allies.size(); i++)
            {
                thisAlly = Level.allies.get(i);
                fileWrite.println(thisAlly.getCharName() + " " +
                                  thisAlly.getCharSpecies() + " " +
                                  thisAlly.getMaxHp() + " " +
                                  thisAlly.getHp() + " " +
                                  (thisAlly.getAtk() - thisAlly.getAtkMod()) + " " +
                                  (thisAlly.getDef() - thisAlly.getDefMod()) + " " +
                                  (thisAlly.getSpd() - thisAlly.getSpdMod()) + " " +
                                  thisAlly.getRange() + " " +
                                  thisAlly.isExhausted() + " " +
                                  (int) thisAlly.getXY().getWidth() + " " +
                                  (int) thisAlly.getXY().getHeight());
            }


            for (int i = 0; i < Level.enemies.size(); i++)
            {
                thisEnemy = Level.enemies.get(i);
                fileWrite.println(thisEnemy.getCharName() + " " +
                                  thisEnemy.getCharSpecies() + " " +
                                  thisEnemy.getMaxHp() + " " +
                                  thisEnemy.getHp() + " " +
                                  thisEnemy.getAtk() + " " +
                                  thisEnemy.getDef() + " " +
                                  thisEnemy.getSpd() + " " +
                                  thisEnemy.getRange() + " " +
                                  thisEnemy.isExhausted() + " " +
                                  (int) thisEnemy.getXY().getWidth() + " " +
                                  (int) thisEnemy.getXY().getHeight());
            }
            fileWrite = new PrintStream(stageFile);
            fileWrite.print(Level.stage);
            fileWrite.close();
        }


        catch (FileNotFoundException e)
        {
            System.out.println("There was a problem finding the file:\n" + e);
        }
    }


    public static void setParsedMap()
    {
        switch (Level.stage)
        {
            case 0:
                parsedMap = readMap("map.txt");
                break;
            case 1:
                parsedMap = readMap("map2.txt");
                break;
            case 2:
                parsedMap = readMap("map3.txt");
                break;
            default:
                break;
        }
    }

    public static void setCharDataList()
    {
        switch (Level.stage)
        {
            case 0:
                charDataList = readSave("initializer.txt");
                break;
            case 1:
                charDataList = readSave("initializer2.txt");
                break;
            case 2:
                charDataList = readSave("initializer3.txt");
                break;
            default:
                break;
        }
    } 

    public static void clearFile(String file)
    {
        try
        {
            File victimFile = new File(file);
            PrintStream writeFile = new PrintStream(victimFile);
            writeFile.print("");
            writeFile.close();
        }
        catch (FileNotFoundException e)
        {
            System.out.println("there was a problem with finding the file\n" + e);
        }
    }

    public static void resetStage() {
        try
        {
            PrintStream fileWrite = new PrintStream(new File("stage.txt"));
            fileWrite.println("0");
            fileWrite.close();
        }
        catch (Exception e)
        {
            System.out.println("oh you're really in trouble now what happened to your stage file");
        }
    }
}

