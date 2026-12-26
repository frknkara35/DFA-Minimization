import java.util.ArrayList;

public class DFA {
    //DFA is defined as a 5-tuple
    private final char[] alphabet;
    private final int statesCount;
    private final int[][] transition;
    private final int initialState;
    private final int[] acceptStates;

    public DFA(int statesCount,char[] alphabet,int[][] transition,int initialState,int[] acceptStates){
        this.statesCount = statesCount;
        this.alphabet = alphabet;
        this.transition = transition;
        this.initialState = initialState;
        this.acceptStates = acceptStates;
    }

    public void sendDetails(){
        System.out.println("Not implemented yet");
        System.out.println("Transition matrix:");
        for(int[]i:transition){
            System.out.println();
            for(int j:i){
                System.out.print(j + " ");
            }
        }
    }

    private int reachableHelper(int state, boolean[] discovered) {
        if (discovered[state]) return 0;
        discovered[state] = true;

        int reachableLength = 1;
        for (int next:this.transition[state]) {
            reachableLength += reachableHelper(next, discovered);
        }
        return reachableLength; 
    }

    private int[] returnReachable(boolean[] discovered){
        int reachableLength = reachableHelper(this.initialState, discovered);
        int[] reachable = new int[reachableLength];
        int idx = 0; 
        for(int i = 0; i < discovered.length; i++){
            if (discovered[i]){
                reachable[idx++] = i;
            }
        }
        return reachable;
    }

    private int findIndex(int[] reachable, int stateId) { //Translate between reachable and state id's
    for (int i = 0; i < reachable.length; i++) {
        if (reachable[i] == stateId) return i;
    }
    return -1;
}

    public boolean[][] constructUndirected(boolean[] discovered,int[] reachable){

        ArrayList<Integer> accept = new ArrayList<>(this.statesCount);
        for(int i:reachable){
            for(int j:this.acceptStates){
                if(i==j){
                    accept.add(i);
                }
            }
        }
        boolean[][] result = new boolean[reachable.length][reachable.length];
        for(int i = 0; i < reachable.length; i++){
            for(int j = i; j < reachable.length; j++){
                if(accept.contains(reachable[i]) != accept.contains(reachable[j])){ //if i and j in different groups connect them
                    result[i][j] = true;
                }
            }
        }
        return result;
    }

    public boolean[][] checkEdges(boolean[][]graph,int[] reachable){
        boolean changeHappened;
        do { 
            changeHappened = false;
            for(int i = 0; i < graph.length; i++){
                for(int j = i; j < graph.length; j++){
                    if(graph[i][j] == false){
                        int sx = reachable[i];
                        int sy = reachable[j];
                        for(int k = 0; k < this.alphabet.length; k++){
                            int sxT = this.transition[sx][k];
                            int syT = this.transition[sy][k];

                            int idxX = findIndex(reachable, sxT);
                            int idxY = findIndex(reachable, syT);

                            int r = Math.min(idxX,idxY); // These lines are added to make sure it ends up on the upper triangle.
                            int c = Math.max(idxX,idxY); // I will find a cleaner way to write this method

                            if(graph[r][c]){
                                changeHappened = true;
                                graph[i][j] = true;
                            }
                        }
                    }
                }
            }
        } while (changeHappened);  

        return graph; //This will be refered as checked
    }

    public boolean[][] symmetrizeGraph(boolean[][]checked){
        for(int i = 0; i < checked.length; i++){
            for(int j = 0; j < checked.length; j++){
                if(checked[i][j]){
                    checked[j][i] = true;
                }
            }
        }
        return checked; //This will be refered as gFinal
    }

    public boolean[][] constructFinalized(boolean[] discovered,int[] reachable){

        boolean [][] graph = this.constructUndirected(discovered, reachable);
        boolean [][] checked = this.checkEdges(graph, reachable);
        boolean [][] gFinal = this.symmetrizeGraph(checked);

        return gFinal;

    }

    public int[][] constructNewTransition(boolean[] discovered,int[] reachable){ //This method is most likely unnecessary but helps for visual and debug

        boolean[][] gFinal = this.constructFinalized(discovered, reachable);


        int[][] newT = new int[gFinal.length][gFinal.length];
        for(int i = 0; i < gFinal.length; i++){
            int[] newState = new int[alphabet.length]; 
            for(int z = 0; z < alphabet.length; z++){
                newState[z] = -1; //Because default value of int array is 0 but a state can and will be 0 
            }
            int counter = 0;
            for(int j= 0; j < gFinal.length; j++){
                if(!gFinal[i][j]){ 
                    newState[counter] = reachable[j];
                    counter++;
                }
                if(counter == alphabet.length){
                    break;
                }
                
            }
            newT[i] = newState;
        }
        return newT;
    }

    private boolean compareArray(int[]a,int[]b){
        for(int i = 0; i < a.length; i++){
            if(a[i] != b[i]) return false;
        }
        return true;
    }

    private boolean compareArray(boolean[]a,boolean[]b){ 
        for(int i = 0; i < a.length; i++){
            if(a[i] != b[i]) return false;
        }
        return true;
    }

    public int[][] constructDuplicatesMap(int[][]newT, int[] reachable){
        int[][] map = new int[reachable.length][2];
        
        for(int i = 0; i < reachable.length; i++){
            map[i][0] = reachable[i];
            map[i][1] = -1;
        }

        for(int i = 0; i < newT.length; i++){
            for(int j = 0; j < i; j++){
                if(this.compareArray(newT[i],newT[j])){
                    map[i][1] = reachable[j];
                    break;
                }
            }
        }

        return map;
    }

    public int[][] minimize(){ 

        boolean[] discovered = new boolean[this.statesCount];
        int[] reachable = this.returnReachable(discovered); 
        

        int[][] newT = constructNewTransition(discovered,reachable);

        int[][] map = constructDuplicatesMap(newT,reachable);

        int pLength = 0;
        for(int[]mapping:map){
            if(mapping[0]==mapping[1] || mapping[1]==-1){
                pLength++;
            }
        }
        int[] preserved = new int[pLength];

        int pCount = 0;
        for(int[]mapping:map){
            if(mapping[0]==mapping[1] || mapping[1]==-1){
                preserved[pCount]=mapping[0];
                pCount++;
            }
        }

        int[][]finalT = new int[pLength][alphabet.length];

        for(int i = 0; i < pLength; i++){
            for(int j = 0; j < alphabet.length; j++){
                int target = transition[preserved[i]][j];
                int targetIndex = findIndex(reachable, target);
                if(map[targetIndex][1] == -1){
                    finalT[i][j] = transition[preserved[i]][j];
                }else{
                    finalT[i][j] = map[targetIndex][1];
                }
            }
        }
        
        return finalT;

        
    }
  
}


