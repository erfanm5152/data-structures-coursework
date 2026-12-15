public class Hash {
    public static int size;


    public static int hash(int vertex){
        return Math.floorMod(vertex, size);
    }
    public static int calculateSize(int numberOfVertexes){
        int prime = Math.max(2, numberOfVertexes);
        while (true){
            if (isPrime(prime)){
                break;
            }
            prime++;
        }
        size = prime;
        return size;
    }

    private static boolean isPrime(int number){
        if (number<=3){return true;}
        if (number%2 == 0 || number%3==0){
            return false;
        }
        for (int i = 5; i <= number / i ; i=i+6) {
            if (number%i == 0 || number%(i+2)==0){
                return false;
            }
        }
        return true;
    }
}
