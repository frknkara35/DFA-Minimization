import java.util.Arrays;
import java.util.Scanner;
public class Main {
        public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[] alphabet = DFAIO.getAlphabet(sc);
        int states = DFAIO.getStates(sc);
        int[][] zbabo = DFAIO.getTransition(sc,states, alphabet);
        for(int[] i:zbabo){
            System.out.println(Arrays.toString(i));
        }
        int initialState = DFAIO.getInitialState(sc);
        System.out.println("initial state= "+initialState);
        int[] acceptStates = DFAIO.getAcceptState(sc);
        System.out.println("acceptstates= "+Arrays.toString(acceptStates));

        DFA dfaObj = new DFA(states, alphabet, zbabo, initialState, acceptStates);
        for(int[]arr:dfaObj.minimize()) System.out.println(Arrays.toString(arr));
    }
    
    
    
    

}
