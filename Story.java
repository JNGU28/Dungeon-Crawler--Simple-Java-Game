/* This code and submitted assignment is my own work. It was written without consulting
code written by other students or code from online resources. Jimmy Nguyen */

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

//Stat-gate, randomization extensions. 

public class Story {
    //Static use 20 just in case.
    static String[] title = new String[20];
    static String[] descriptions = new String[20];
    
    static String[][] choices = new String[20][5];
    static int[][] destinations = new int[20][5];
    static int[][] choiceStatIndexes = new int[20][5];
    static int[][] choiceStatChanges = new int[20][5];
    static int[][] choiceRequirements = new int[20][5];


    static int[] choiceCounts = new int[20];
    static int[] stats = {75,40,0};

    static int currentScene = 0;
    static int turns = 0;
    static Scanner input = new Scanner(System.in);
    static String gamelog = "";

    public static void main(String[] args){
        if(args.length < 2){
            System.out.println("Usage: java Story <story_file> <output_log_file>");
            return; //Stop if no output or input file.
        }
        try{
            loadStory(args[0]);
            while(!isGameOver()){
                displayScene();

                displayChoices();

                processChoice();
            }

            displayScene();

            System.out.println("\nGame Over!");

            saveLog(args[1]); 

        }
        catch(FileNotFoundException e){
            System.out.println("Error: File not found");
        }
        catch(IOException e){
            System.out.println("Can't write to file");
        }


    }
    
    //We need helper methods

    //Load Story, throw if not found here.
    public static void loadStory(String filename) throws FileNotFoundException{

        Scanner fileInput = new Scanner(new File(filename));

        while(fileInput.hasNextLine()){
            String line = fileInput.nextLine();
                //ignore comments here
                if(line.isBlank()|| line.trim().startsWith("#")){
                    continue;
                }
                //will simplify using another scanner with split.
                String[] parts = line.split("\\|"); //space a |
                //need to get ride of whitespace, use trim to get rid of space, or modify txt file.
                //this loops back at start, use parts[0] to get scene.
                //scene, id, title, description, 0,1,2,3 index.
                if(parts[0].trim().equals("SCENE")){
                    int id = Integer.parseInt(parts[1].trim());

                    title[id] = parts[2].trim();

                    descriptions[id] = parts[3].trim();
                }
                else if (parts[0].trim().equals("CHOICE")){
                    int from = Integer.parseInt(parts[1].trim());

                    int choiceIndex = choiceCounts[from];

                    choices[from][choiceIndex] = parts[2].trim();

                    destinations[from][choiceIndex] = Integer.parseInt(parts[3].trim());

                    choiceStatIndexes[from][choiceIndex] = Integer.parseInt(parts[4].trim());

                    choiceStatChanges[from][choiceIndex] = Integer.parseInt(parts[5].trim());

                    choiceRequirements[from][choiceIndex] = Integer.parseInt(parts[6].trim());

                    choiceCounts[from]++;
                }
        }
        fileInput.close();
    }

    //display current scene
    public static void displayScene(){
        System.out.println("\n========================");

        System.out.println(title[currentScene]);

        System.out.println(descriptions[currentScene]);

        System.out.println("========================");

        System.out.println("Health: " + stats[0]);
        System.out.println("Energy: " + stats[1]);
        System.out.println("Gold: " + stats[2]);

        gamelog += "\n" + title[currentScene] + "\n";
        gamelog += descriptions[currentScene] + "\n";
    }

    //display available choices
    public static void displayChoices(){
        System.out.println("\nWhat would you like to do?");
        //for loop here.
        for(int i = 0; i <choiceCounts[currentScene]; i++){
            int requirement = choiceRequirements[currentScene][i];

            if(stats[1] < requirement){
                System.out.println((i+1) + ". " + choices[currentScene][i] + " LOCKED -- Requires " + requirement + " energy");

            }
            else{
            System.out.println((i + 1) + ". " + choices[currentScene][i]);
            }
        }
    }

    //Process player decision
    public static void processChoice(){
        System.out.println("\nEnter your choice: ");

        //what if letters?
        if(!input.hasNextInt()){
            System.out.println("Please enter a number");
            input.next();
            return;
        }
        int choice = input.nextInt() - 1; //convert to index.

        if(choice < 0 || choice >= choiceCounts[currentScene]){
            System.out.println("Invalid choice, try again");
            return;
        }

        int requirement = choiceRequirements[currentScene][choice];

        if(stats[1] < requirement){
            System.out.println("You don't have enough energy");
            return;
        }

        gamelog += "Choice: " + choices[currentScene][choice] + "\n";

        updateStats(choice);
        //random event
        if(currentScene == 5 && choices[currentScene][choice].equals("Fight the monster")){

            double chance = Math.random();
            if(chance < 0.30){
                System.out.println("The monster overpowered you");
                gamelog += "Random event, monster defeats you \n";

                currentScene = 8;
            }
            else{
                System.out.println("You successfully defeated the monster");
                gamelog += "Random event, you defeated the monster \n";

                currentScene = destinations[currentScene][choice];

            }
        }
        else{
        currentScene = destinations[currentScene][choice];
        }
        turns++;

    }

    //update player stats
    public static void updateStats(int choice){
        int statIndex = choiceStatIndexes[currentScene][choice];

        int change = choiceStatChanges[currentScene][choice];

        stats[statIndex] += change;
    }
    
    //check to see if game ended
    public static boolean isGameOver(){
        return currentScene == 7 || currentScene == 8 || stats[0] <= 0;
        //escape, death or death bruh.
    }

    //save to output file
    public static void saveLog(String filename) throws IOException{

        try(BufferedWriter output = Files.newBufferedWriter(Paths.get(filename))){

            output.write(gamelog);
            output.newLine();

            output.write("Total turns: " + turns);
            output.newLine();

            output.write("Final health: " + stats[0]);
            output.newLine();

            output.write("Final energy: " + stats[1]);
            output.newLine();

            output.write("Final gold: " + stats[2]);
        }

        System.out.println("Game Saved!");
    }

}
