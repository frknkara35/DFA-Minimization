import java.util.Arrays;
import java.util.Scanner;

public class DFAIO {
    public static char[] getAlphabet(Scanner sc){
        System.out.print("Enter the alphabet (each letter is a single character): ");
        String input = sc.nextLine();
        return input.replace(" ","").toCharArray(); 
    }

    public static int getStates(Scanner sc){
        System.out.print("Enter the number of states: ");
        int states = sc.nextInt();
        return states;
    }

    public static int[][] getTransition(Scanner sc, int states, char[] alphabet){
        int[][] transition = new int[states][alphabet.length];
        System.out.println("Enter each state for " + Arrays.toString(alphabet) + " (e.g. s0 => s2 s1  or  s0 => 2 1)");
        for(int i = 0; i < states; i++){
            System.out.print("s"+i+" => ");
            for(int j = 0; j < alphabet.length; j++){
                transition[i][j] = Integer.parseInt(sc.next().replace("s", ""));
            }
        }
        return transition;
    }

    public static int getInitialState(Scanner sc){
        System.out.print("Enter the initial state (e.g. s0 or 0): ");
        int initialState = Integer.parseInt(sc.next().replace("s", ""));
        return initialState;
    }

    public static int[] getAcceptState(Scanner sc){
        System.out.print("How many accept states do you have: ");
        int amount = sc.nextInt();
        int[] result = new int[amount];
        System.out.print("Enter the accept states (e.g. s2 s3 or 2 3): ");
        for (int i = 0; i < amount; i++) {
            result[i] = Integer.parseInt(sc.next().replace("s", ""));
        }
        return result;
    }


}
